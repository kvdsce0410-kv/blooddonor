import crypto from 'node:crypto';
import type {
  AccountStatus,
  AdminProfile,
  Announcement,
  AvailabilityStatus,
  BloodGroup,
  BloodRequest,
  BloodStock,
  CampStatus,
  DonationCamp,
  DonationRecord,
  DonorProfile,
  NotificationCategory,
  NotificationItem,
  ReportData,
  RequestStatus,
  RequestUrgency,
  SeekerProfile,
  User,
  UserRole,
} from '../src/types.ts';
import { BLOOD_GROUPS } from '../src/types.ts';

interface StoredUser extends User {
  passwordHash: string;
}

interface StoredDonor {
  donorId: number;
  userId: number;
  donorCode: string;
  bloodGroup: BloodGroup;
  lastDonationDate: string | null;
  availabilityStatus: AvailabilityStatus;
  totalDonations: number;
}

interface StoredSeeker {
  seekerId: number;
  userId: number;
  seekerCode: string;
  bloodGroupRequired: BloodGroup;
  hospitalName: string;
  patientName: string;
  unitsRequired: number;
  requiredDate: string | null;
}

interface StoredAdmin {
  adminId: number;
  userId: number;
  adminCode: string;
  department: string;
  designation: string;
  joinedDate: string;
}

interface StoredCamp {
  campId: number;
  campName: string;
  campDate: string;
  campTime: string;
  location: string;
  city: string;
  description: string;
  imagePath: string | null;
  status: CampStatus;
  createdBy: number | null;
  createdAt: string;
}

interface CampRegistration {
  registrationId: number;
  campId: number;
  userId: number;
  registeredAt: string;
}

const PBKDF2_ITERATIONS = 10000;
const KEY_LENGTH = 32;

export function hashPassword(password: string): string {
  const salt = crypto.randomBytes(16).toString('base64');
  const derived = crypto.pbkdf2Sync(password, Buffer.from(salt, 'base64'), PBKDF2_ITERATIONS, KEY_LENGTH, 'sha256');
  return `${PBKDF2_ITERATIONS}:${salt}:${derived.toString('base64')}`;
}

export function verifyPassword(plainPassword: string, storedHash: string): boolean {
  const parts = storedHash.split(':');
  if (parts.length !== 3) return false;
  const iterations = Number(parts[0]);
  const salt = Buffer.from(parts[1], 'base64');
  const expected = Buffer.from(parts[2], 'base64');
  const derived = crypto.pbkdf2Sync(plainPassword, salt, iterations, expected.length, 'sha256');
  if (derived.length !== expected.length) return false;
  return crypto.timingSafeEqual(derived, expected);
}

export function stripPassword(u: StoredUser): User {
  const { passwordHash: _ignored, ...safe } = u;
  return safe;
}

function addDays(isoDate: string, days: number): string {
  const d = new Date(`${isoDate}T00:00:00Z`);
  d.setUTCDate(d.getUTCDate() + days);
  return d.toISOString().slice(0, 10);
}

function todayIso(): string {
  return new Date().toISOString().slice(0, 10);
}

function nextEligibleDate(lastDonationDate: string | null): string | null {
  if (!lastDonationDate) return null;
  return addDays(lastDonationDate, 90);
}

/**
 * In-memory database mirroring sql/schema.sql.
 * Data resets when the container restarts.
 */
class BloodDonorStore {
  users: StoredUser[] = [];
  donorDetails: StoredDonor[] = [];
  seekerDetails: StoredSeeker[] = [];
  adminDetails: StoredAdmin[] = [];
  bloodRequests: BloodRequest[] = [];
  bloodstock: BloodStock[] = [];
  donationCamps: StoredCamp[] = [];
  campRegistrations: CampRegistration[] = [];
  notifications: NotificationItem[] = [];
  announcements: Announcement[] = [];
  donations: DonationRecord[] = [];
  sessions = new Map<string, number>();

  private seq = {
    user: 1,
    donor: 1,
    seeker: 1,
    admin: 1,
    request: 1,
    stock: 1,
    camp: 1,
    reg: 1,
    notif: 1,
    ann: 1,
    donation: 1,
  };

  constructor() {
    this.initializeEmptyDatabase();
  }

  private createCode(prefix: string, num: number): string {
    return `${prefix}-${String(1000 + num)}`;
  }

  nextCampId(): number {
    return this.seq.camp++;
  }

  nextRegistrationId(): number {
    return this.seq.reg++;
  }

  initializeEmptyDatabase() {
    this.users = [];
    this.donorDetails = [];
    this.seekerDetails = [];
    this.adminDetails = [];
    this.bloodRequests = [];
    this.bloodstock = [];
    this.donationCamps = [];
    this.campRegistrations = [];
    this.notifications = [];
    this.announcements = [];
    this.donations = [];
    this.sessions.clear();

    this.seq = {
      user: 1,
      donor: 1,
      seeker: 1,
      admin: 1,
      request: 1,
      stock: 1,
      camp: 1,
      reg: 1,
      notif: 1,
      ann: 1,
      donation: 1,
    };

    // Initialize all 8 standard blood groups at 0 units with no records
    for (const bg of BLOOD_GROUPS) {
      this.bloodstock.push({
        stockId: this.seq.stock++,
        bloodGroup: bg,
        unitsAvailable: 0,
        lastUpdated: new Date().toISOString(),
      });
    }
  }

  // Database starts completely empty (all seeded demo records removed).

  private insertUserRaw(input: {
    fullName: string;
    email: string;
    passwordPlain: string;
    role: UserRole;
    dob: string | null;
    gender: string;
    mobile: string;
    address: string;
    city: string;
    state: string;
    pinCode: string;
  }): StoredUser {
    const user: StoredUser = {
      userId: this.seq.user++,
      fullName: input.fullName,
      email: input.email.toLowerCase(),
      passwordHash: hashPassword(input.passwordPlain),
      role: input.role,
      dob: input.dob,
      gender: input.gender,
      mobile: input.mobile,
      address: input.address,
      city: input.city,
      state: input.state,
      pinCode: input.pinCode,
      profileImage: null,
      status: 'Active',
      notifyEmail: true,
      notifyUrgent: true,
      privacyPublicProfile: true,
      createdAt: new Date().toISOString(),
    };
    this.users.push(user);
    return user;
  }

  createSession(userId: number): string {
    const token = crypto.randomBytes(24).toString('hex');
    this.sessions.set(token, userId);
    return token;
  }

  getUserByToken(token: string | undefined): StoredUser | null {
    if (!token) return null;
    const uid = this.sessions.get(token);
    if (!uid) return null;
    return this.users.find((u) => u.userId === uid) ?? null;
  }

  deleteSession(token: string | undefined) {
    if (token) this.sessions.delete(token);
  }

  findUserByEmail(email: string): StoredUser | undefined {
    return this.users.find((u) => u.email.toLowerCase() === email.trim().toLowerCase());
  }

  findUserById(userId: number): StoredUser | undefined {
    return this.users.find((u) => u.userId === userId);
  }

  addNotification(title: string, message: string, category: NotificationCategory, userId: number | null = null) {
    this.notifications.unshift({
      notificationId: this.seq.notif++,
      userId,
      title,
      message,
      category,
      isRead: false,
      createdAt: new Date().toISOString(),
    });
  }

  addAnnouncement(ann: Omit<Announcement, 'announcementId'>) {
    this.announcements.unshift({
      announcementId: this.seq.ann++,
      ...ann,
    });
  }

  registerUserWithRole(payload: {
    fullName: string;
    email: string;
    password: string;
    role: UserRole;
    dob: string | null;
    gender: string;
    mobile: string;
    address: string;
    city: string;
    state: string;
    pinCode: string;
    bloodGroup?: BloodGroup;
    availabilityStatus?: AvailabilityStatus;
    lastDonationDate?: string | null;
    hospitalName?: string;
    patientName?: string;
    unitsRequired?: number;
    requiredDate?: string | null;
    department?: string;
    designation?: string;
  }): User {
    if (this.findUserByEmail(payload.email)) {
      throw new Error('An account with this email address already exists.');
    }
    const user = this.insertUserRaw({
      fullName: payload.fullName.trim(),
      email: payload.email.trim(),
      passwordPlain: payload.password,
      role: payload.role,
      dob: payload.dob,
      gender: payload.gender,
      mobile: payload.mobile.trim(),
      address: payload.address.trim(),
      city: payload.city.trim(),
      state: payload.state.trim(),
      pinCode: payload.pinCode.trim(),
    });

    if (payload.role === 'DONOR') {
      const bg = payload.bloodGroup ?? 'O+';
      this.donorDetails.push({
        donorId: this.seq.donor,
        userId: user.userId,
        donorCode: this.createCode('DNR', this.seq.donor++),
        bloodGroup: bg,
        lastDonationDate: payload.lastDonationDate || null,
        availabilityStatus: payload.availabilityStatus ?? 'Available to Donate',
        totalDonations: payload.lastDonationDate ? 1 : 0,
      });
      this.addNotification('New Donor Registered', `${user.fullName} (${bg}) joined from ${user.city}.`, 'System Update');
    } else if (payload.role === 'SEEKER') {
      this.seekerDetails.push({
        seekerId: this.seq.seeker,
        userId: user.userId,
        seekerCode: this.createCode('SKR', this.seq.seeker++),
        bloodGroupRequired: payload.bloodGroup ?? 'O+',
        hospitalName: (payload.hospitalName ?? '').trim(),
        patientName: (payload.patientName ?? '').trim(),
        unitsRequired: Math.max(1, Number(payload.unitsRequired ?? 1)),
        requiredDate: payload.requiredDate || todayIso(),
      });
      this.addNotification('New Blood Seeker Registered', `${user.fullName} registered from ${user.city}.`, 'System Update');
    } else {
      this.adminDetails.push({
        adminId: this.seq.admin,
        userId: user.userId,
        adminCode: this.createCode('ADM', this.seq.admin++),
        department: (payload.department ?? 'Blood Bank Operations').trim(),
        designation: (payload.designation ?? 'Administrator').trim(),
        joinedDate: todayIso(),
      });
      this.addNotification('New Administrator Added', `${user.fullName} joined as Administrator.`, 'System Update');
    }

    return stripPassword(user);
  }

  getDonorProfile(userId: number): DonorProfile | null {
    const d = this.donorDetails.find((x) => x.userId === userId);
    const u = this.findUserById(userId);
    if (!d || !u) return null;
    return {
      ...d,
      nextEligibleDate: nextEligibleDate(d.lastDonationDate),
      user: stripPassword(u),
    };
  }

  getSeekerProfile(userId: number): SeekerProfile | null {
    const s = this.seekerDetails.find((x) => x.userId === userId);
    const u = this.findUserById(userId);
    if (!s || !u) return null;
    const reqs = this.bloodRequests
      .filter((r) => r.requesterUserId === userId)
      .sort((a, b) => b.createdAt.localeCompare(a.createdAt));
    return {
      ...s,
      totalRequests: reqs.length,
      lastRequestDate: reqs[0] ? reqs[0].createdAt.slice(0, 10) : null,
      user: stripPassword(u),
    };
  }

  getAdminProfile(userId: number): AdminProfile | null {
    const a = this.adminDetails.find((x) => x.userId === userId);
    const u = this.findUserById(userId);
    if (!a || !u) return null;
    return {
      ...a,
      user: stripPassword(u),
    };
  }

  getCampViews(userId?: number): DonationCamp[] {
    return [...this.donationCamps]
      .sort((a, b) => a.campDate.localeCompare(b.campDate))
      .map((c) => {
        const regs = this.campRegistrations.filter((r) => r.campId === c.campId);
        return {
          ...c,
          registeredCount: regs.length,
          isRegistered: userId ? regs.some((r) => r.userId === userId) : false,
        };
      });
  }

  createBloodRequest(input: {
    requesterUserId: number;
    patientName: string;
    bloodGroup: BloodGroup;
    hospitalName: string;
    city: string;
    unitsRequired: number;
    requiredDate: string;
    urgency: RequestUrgency;
    notes: string;
  }): BloodRequest {
    const req: BloodRequest = {
      requestId: this.seq.request,
      requestCode: this.createCode('REQ', this.seq.request++),
      requesterUserId: input.requesterUserId,
      patientName: input.patientName.trim(),
      bloodGroup: input.bloodGroup,
      hospitalName: input.hospitalName.trim(),
      city: input.city.trim(),
      unitsRequired: Math.max(1, Math.min(20, Number(input.unitsRequired || 1))),
      requiredDate: input.requiredDate,
      urgency: input.urgency,
      status: 'Pending',
      notes: (input.notes || '').trim(),
      createdAt: new Date().toISOString(),
    };
    this.bloodRequests.unshift(req);

    if (req.urgency === 'Emergency') {
      this.addAnnouncement({
        title: 'Urgent Blood Required',
        category: 'Emergency',
        bloodGroup: req.bloodGroup,
        location: `${req.hospitalName}, ${req.city}`,
        details: `Patient ${req.patientName} urgently requires ${req.unitsRequired} unit(s) of ${req.bloodGroup}.`,
        postedDate: todayIso(),
        campId: null,
      });
      this.addNotification(
        'Urgent Blood Request',
        `${req.bloodGroup} required (${req.unitsRequired} units) at ${req.hospitalName}, ${req.city}`,
        'Urgent Blood Request'
      );
    }
    return req;
  }

  updateRequestStatus(requestId: number, status: RequestStatus, actorUserId?: number) {
    const req = this.bloodRequests.find((r) => r.requestId === requestId);
    if (!req) throw new Error('Blood request not found.');
    if (req.status === 'Completed' || req.status === 'Cancelled') {
      throw new Error(`This request is already ${req.status.toLowerCase()} and cannot be updated.`);
    }
    req.status = status;

    if (status === 'Completed' && actorUserId) {
      this.donations.unshift({
        donationId: this.seq.donation++,
        donorUserId: actorUserId,
        requestId: req.requestId,
        campId: null,
        bloodGroup: req.bloodGroup,
        units: req.unitsRequired,
        donationDate: todayIso(),
        location: `${req.hospitalName}, ${req.city}`,
      });
      const donor = this.donorDetails.find((d) => d.userId === actorUserId);
      if (donor) {
        donor.totalDonations += 1;
        donor.lastDonationDate = todayIso();
      }
    }
    return req;
  }

  deleteUser(userId: number) {
    this.users = this.users.filter((u) => u.userId !== userId);
    this.donorDetails = this.donorDetails.filter((d) => d.userId !== userId);
    this.seekerDetails = this.seekerDetails.filter((s) => s.userId !== userId);
    this.adminDetails = this.adminDetails.filter((a) => a.userId !== userId);
    this.bloodRequests = this.bloodRequests.filter((r) => r.requesterUserId !== userId);
    this.campRegistrations = this.campRegistrations.filter((r) => r.userId !== userId);
    this.donations = this.donations.filter((d) => d.donorUserId !== userId);
    for (const [tok, uid] of this.sessions.entries()) {
      if (uid === userId) this.sessions.delete(tok);
    }
  }

  generateReport(reportType: string): ReportData {
    const initBgMap = () => {
      const m = new Map<string, number>();
      for (const bg of BLOOD_GROUPS) m.set(bg, 0);
      return m;
    };

    if (reportType === 'Seeker Report') {
      const counts = initBgMap();
      const rows = [...this.seekerDetails]
        .sort((a, b) => b.seekerId - a.seekerId)
        .map((s) => {
          const u = this.findUserById(s.userId);
          counts.set(s.bloodGroupRequired, (counts.get(s.bloodGroupRequired) ?? 0) + 1);
          return [
            s.seekerCode,
            u?.fullName ?? '-',
            s.bloodGroupRequired,
            s.hospitalName,
            u?.city ?? '-',
            String(s.unitsRequired),
            u?.status ?? 'Active',
          ];
        });
      return {
        reportTitle: 'Seeker Report',
        summaryLine: `Total Registered Seekers: ${rows.length}`,
        columns: ['Seeker ID', 'Name', 'Blood Group Needed', 'Hospital', 'City', 'Units', 'Status'],
        rows,
        chartSeries: Array.from(counts.entries()).map(([label, value]) => ({ label, value })),
      };
    }

    if (reportType === 'Blood Request Report') {
      const counts = new Map<string, number>([
        ['Pending', 0],
        ['In Progress', 0],
        ['Completed', 0],
        ['Cancelled', 0],
      ]);
      const rows = [...this.bloodRequests]
        .sort((a, b) => b.createdAt.localeCompare(a.createdAt))
        .map((r) => {
          counts.set(r.status, (counts.get(r.status) ?? 0) + 1);
          return [
            r.requestCode,
            r.patientName,
            r.bloodGroup,
            r.hospitalName,
            String(r.unitsRequired),
            r.urgency,
            r.status,
          ];
        });
      return {
        reportTitle: 'Blood Request Report',
        summaryLine: `Total Blood Requests: ${rows.length}`,
        columns: ['Request Code', 'Patient', 'Blood Group', 'Hospital', 'Units', 'Urgency', 'Status'],
        rows,
        chartSeries: Array.from(counts.entries()).map(([label, value]) => ({ label, value })),
      };
    }

    if (reportType === 'Bloodstock Report') {
      let totalUnits = 0;
      const ordered = BLOOD_GROUPS.map(
        (bg) =>
          this.bloodstock.find((s) => s.bloodGroup === bg) ?? {
            stockId: 0,
            bloodGroup: bg,
            unitsAvailable: 0,
            lastUpdated: new Date().toISOString(),
          }
      );
      const rows = ordered.map((s) => {
        totalUnits += s.unitsAvailable;
        return [s.bloodGroup, String(s.unitsAvailable), s.lastUpdated.replace('T', ' ').slice(0, 19)];
      });
      return {
        reportTitle: 'Bloodstock Report',
        summaryLine: `Total Available Blood Units: ${totalUnits}`,
        columns: ['Blood Group', 'Units Available', 'Last Updated'],
        rows,
        chartSeries: ordered.map((s) => ({ label: s.bloodGroup, value: s.unitsAvailable })),
      };
    }

    if (reportType === 'Donation Camp Report') {
      let totalRegs = 0;
      const series: { label: string; value: number }[] = [];
      const rows = [...this.donationCamps]
        .sort((a, b) => b.campDate.localeCompare(a.campDate))
        .map((c) => {
          const cnt = this.campRegistrations.filter((r) => r.campId === c.campId).length;
          totalRegs += cnt;
          const shortLabel = c.campName.length > 14 ? `${c.campName.slice(0, 12)}..` : c.campName;
          series.push({ label: shortLabel, value: cnt });
          return [c.campName, c.campDate, c.campTime, c.location, c.city, c.status, String(cnt)];
        });
      return {
        reportTitle: 'Donation Camp Report',
        summaryLine: `Total Camps: ${rows.length} | Total Registrations: ${totalRegs}`,
        columns: ['Camp Name', 'Date', 'Time', 'Location', 'City', 'Status', 'Registrations'],
        rows,
        chartSeries: series,
      };
    }

    // Default: Donor Report
    const counts = initBgMap();
    const rows = [...this.donorDetails]
      .sort((a, b) => b.donorId - a.donorId)
      .map((d) => {
        const u = this.findUserById(d.userId);
        counts.set(d.bloodGroup, (counts.get(d.bloodGroup) ?? 0) + 1);
        return [
          d.donorCode,
          u?.fullName ?? '-',
          d.bloodGroup,
          u?.city ?? '-',
          d.availabilityStatus,
          String(d.totalDonations),
          u?.status ?? 'Active',
        ];
      });
    return {
      reportTitle: 'Donor Report',
      summaryLine: `Total Registered Donors: ${rows.length}`,
      columns: ['Donor ID', 'Name', 'Blood Group', 'City', 'Availability', 'Donations', 'Status'],
      rows,
      chartSeries: Array.from(counts.entries()).map(([label, value]) => ({ label, value })),
    };
  }
}

export const store = new BloodDonorStore();
