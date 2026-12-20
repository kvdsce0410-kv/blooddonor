import express from 'express';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { createServer as createViteServer } from 'vite';
import { hashPassword, store, stripPassword, verifyPassword } from './server/store.ts';
import type {
  AccountStatus,
  AvailabilityStatus,
  BloodGroup,
  CampStatus,
  RequestUrgency,
  UserRole,
} from './src/types.ts';
import { BLOOD_GROUPS } from './src/types.ts';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const EMAIL_RE = /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;
const PIN_RE = /^[0-9]{5,6}$/;
const ISO_DATE_RE = /^\d{4}-\d{2}-\d{2}$/;

function isValidMobile(mobile: string): boolean {
  const digits = mobile.replace(/[^0-9]/g, '');
  return digits.length >= 10 && digits.length <= 15;
}

function getBearerToken(req: express.Request): string | undefined {
  const header = req.headers.authorization;
  if (!header || !header.startsWith('Bearer ')) return undefined;
  return header.slice(7).trim();
}

function getAuthUser(req: express.Request) {
  return store.getUserByToken(getBearerToken(req));
}

function requireAuth(req: express.Request, res: express.Response) {
  const user = getAuthUser(req);
  if (!user) {
    res.status(401).json({ error: 'Authentication required. Please sign in.' });
    return null;
  }
  if (user.status === 'Inactive') {
    res.status(403).json({ error: 'This account is deactivated.' });
    return null;
  }
  return user;
}

function requireAdmin(req: express.Request, res: express.Response) {
  const user = requireAuth(req, res);
  if (!user) return null;
  if (user.role !== 'ADMIN') {
    res.status(403).json({ error: 'Administrator access required.' });
    return null;
  }
  return user;
}

function mapRoleLabel(label: string): UserRole {
  const lower = (label || '').trim().toLowerCase();
  if (lower === 'donor') return 'DONOR';
  if (lower === 'blood seeker' || lower === 'seeker') return 'SEEKER';
  if (lower === 'admin' || lower === 'administrator') return 'ADMIN';
  return label.toUpperCase() as UserRole;
}

function roleLabel(role: UserRole): string {
  if (role === 'DONOR') return 'Donor';
  if (role === 'SEEKER') return 'Blood Seeker';
  return 'Admin';
}

function isValidImageUrlOrData(val: unknown): val is string {
  if (typeof val !== 'string') return false;
  if (val.startsWith('/assets/')) return true;
  if (val.startsWith('data:image/png;base64,') || val.startsWith('data:image/jpeg;base64,') || val.startsWith('data:image/webp;base64,')) {
    return val.length < 3_000_000;
  }
  return false;
}

function csvEscape(value: string): string {
  const needsQuotes = /[",\n\r]/.test(value);
  const escaped = value.replace(/"/g, '""');
  return needsQuotes ? `"${escaped}"` : escaped;
}

async function startServer() {
  const app = express();
  app.use(express.json({ limit: '4mb' }));

  // ─── Health Check ───────────────────────────────────────────────────────────
  app.get('/api/health', (_req, res) => {
    res.json({
      status: 'ok',
      timestamp: new Date().toISOString(),
      usersCount: store.users.length,
    });
  });

  // ─── Auth Routes ────────────────────────────────────────────────────────────
  app.post('/api/auth/login', (req, res) => {
    const email = String(req.body?.email ?? '').trim();
    const password = String(req.body?.password ?? '');
    const selectedRole = String(req.body?.role ?? 'Donor');

    if (!EMAIL_RE.test(email)) {
      res.status(400).json({ error: 'Please enter a valid email address.' });
      return;
    }
    if (!password) {
      res.status(400).json({ error: 'Please enter your password.' });
      return;
    }
    const user = store.findUserByEmail(email);
    if (!user) {
      res.status(401).json({ error: 'No account found for that email address.' });
      return;
    }
    if (user.status === 'Inactive') {
      res.status(403).json({ error: 'This account is currently deactivated. Please contact an Administrator.' });
      return;
    }
    if (!verifyPassword(password, user.passwordHash)) {
      res.status(401).json({ error: 'Invalid email or password.' });
      return;
    }
    const expectedRole = mapRoleLabel(selectedRole);
    if (expectedRole !== user.role) {
      res.status(400).json({
        error: `Selected role (${selectedRole}) does not match your registered account role (${roleLabel(user.role)}).`,
      });
      return;
    }
    const token = store.createSession(user.userId);
    res.json({ token, user: stripPassword(user) });
  });

  app.post('/api/auth/register', (req, res) => {
    const b = req.body ?? {};
    const fullName = String(b.fullName ?? '').trim();
    const email = String(b.email ?? '').trim();
    const password = String(b.password ?? '');
    const dob = String(b.dob ?? '').trim();
    const gender = String(b.gender ?? 'Female').trim();
    const mobile = String(b.mobile ?? '').trim();
    const address = String(b.address ?? '').trim();
    const city = String(b.city ?? '').trim();
    const state = String(b.state ?? '').trim();
    const pinCode = String(b.pinCode ?? '').trim();
    const role = mapRoleLabel(String(b.accountType ?? b.role ?? 'Donor'));

    if (!fullName || !ISO_DATE_RE.test(dob) || !isValidMobile(mobile) || !EMAIL_RE.test(email) || !address || !city || !state || !PIN_RE.test(pinCode)) {
      res.status(400).json({
        error: 'Please fill all required fields accurately (valid DOB, 10-digit mobile, email, and 5/6-digit PIN code).',
      });
      return;
    }
    if (password.length < 6) {
      res.status(400).json({ error: 'Password must be at least 6 characters long.' });
      return;
    }

    if (role === 'DONOR') {
      const lastDon = b.lastDonationDate ? String(b.lastDonationDate).trim() : null;
      if (lastDon && !ISO_DATE_RE.test(lastDon)) {
        res.status(400).json({ error: 'Invalid Last Donation Date. Use YYYY-MM-DD.' });
        return;
      }
      if (!BLOOD_GROUPS.includes(b.bloodGroup as BloodGroup)) {
        res.status(400).json({ error: 'Please select a valid blood group.' });
        return;
      }
    } else if (role === 'SEEKER') {
      if (!String(b.hospitalName ?? '').trim() || !String(b.patientName ?? '').trim() || !ISO_DATE_RE.test(String(b.requiredDate ?? ''))) {
        res.status(400).json({ error: 'Please fill Hospital Name, Patient Name, and valid Required Date.' });
        return;
      }
    } else if (role === 'ADMIN') {
      if (!String(b.department ?? '').trim() || !String(b.designation ?? '').trim()) {
        res.status(400).json({ error: 'Please fill Department and Designation.' });
        return;
      }
    } else {
      res.status(400).json({ error: 'Invalid account type.' });
      return;
    }

    try {
      const user = store.registerUserWithRole({
        fullName,
        email,
        password,
        role,
        dob,
        gender,
        mobile,
        address,
        city,
        state,
        pinCode,
        bloodGroup: b.bloodGroup as BloodGroup,
        availabilityStatus: (b.availabilityStatus as AvailabilityStatus) || 'Available to Donate',
        lastDonationDate: b.lastDonationDate ? String(b.lastDonationDate).trim() : null,
        hospitalName: b.hospitalName,
        patientName: b.patientName,
        unitsRequired: Number(b.unitsRequired ?? 1),
        requiredDate: b.requiredDate,
        department: b.department,
        designation: b.designation,
      });
      const token = store.createSession(user.userId);
      res.status(201).json({ token, user });
    } catch (err) {
      res.status(409).json({ error: (err as Error).message });
    }
  });

  app.post('/api/auth/forgot-password', (req, res) => {
    const email = String(req.body?.email ?? '').trim();
    const mobile = String(req.body?.mobile ?? '').trim();
    const newPassword = String(req.body?.newPassword ?? '');
    if (!EMAIL_RE.test(email) || !isValidMobile(mobile) || newPassword.length < 6) {
      res.status(400).json({ error: 'Please provide valid email, mobile, and new password (6+ chars).' });
      return;
    }
    const user = store.findUserByEmail(email);
    if (!user) {
      res.status(404).json({ error: 'No account found with that email.' });
      return;
    }
    if (user.mobile.replace(/[^0-9]/g, '') !== mobile.replace(/[^0-9]/g, '')) {
      res.status(400).json({ error: 'Registered mobile number does not match our records.' });
      return;
    }
    user.passwordHash = hashPassword(newPassword);
    res.json({ message: 'Password updated successfully. You can now sign in.' });
  });

  app.post('/api/auth/logout', (req, res) => {
    store.deleteSession(getBearerToken(req));
    res.json({ ok: true });
  });

  app.get('/api/auth/me', (req, res) => {
    const user = requireAuth(req, res);
    if (!user) return;
    res.json({ user: stripPassword(user) });
  });

  // ─── Settings & Account Routes ──────────────────────────────────────────────
  app.post('/api/account/change-password', (req, res) => {
    const user = requireAuth(req, res);
    if (!user) return;
    const currentPassword = String(req.body?.currentPassword ?? '');
    const newPassword = String(req.body?.newPassword ?? '');
    if (newPassword.length < 6) {
      res.status(400).json({ error: 'New password must be at least 6 characters.' });
      return;
    }
    if (!verifyPassword(currentPassword, user.passwordHash)) {
      res.status(400).json({ error: 'Current password is incorrect.' });
      return;
    }
    user.passwordHash = hashPassword(newPassword);
    res.json({ message: 'Password updated successfully.' });
  });

  app.put('/api/account/preferences', (req, res) => {
    const user = requireAuth(req, res);
    if (!user) return;
    if (typeof req.body?.notifyEmail === 'boolean') user.notifyEmail = req.body.notifyEmail;
    if (typeof req.body?.notifyUrgent === 'boolean') user.notifyUrgent = req.body.notifyUrgent;
    if (typeof req.body?.privacyPublicProfile === 'boolean') user.privacyPublicProfile = req.body.privacyPublicProfile;
    res.json({ user: stripPassword(user) });
  });

  app.put('/api/account/avatar', (req, res) => {
    const user = requireAuth(req, res);
    if (!user) return;
    const dataUrl = req.body?.profileImage;
    if (!isValidImageUrlOrData(dataUrl)) {
      res.status(400).json({ error: 'Invalid image format or file too large (max 2MB).' });
      return;
    }
    user.profileImage = dataUrl;
    res.json({ user: stripPassword(user) });
  });

  app.delete('/api/account', (req, res) => {
    const user = requireAuth(req, res);
    if (!user) return;
    store.deleteUser(user.userId);
    res.json({ message: 'Account deleted successfully.' });
  });

  // ─── Profiles ───────────────────────────────────────────────────────────────
  app.get('/api/profile', (req, res) => {
    const user = requireAuth(req, res);
    if (!user) return;
    if (user.role === 'DONOR') {
      res.json({ profile: store.getDonorProfile(user.userId) });
      return;
    }
    if (user.role === 'SEEKER') {
      res.json({ profile: store.getSeekerProfile(user.userId) });
      return;
    }
    res.json({ profile: store.getAdminProfile(user.userId) });
  });

  app.put('/api/profile', (req, res) => {
    const user = requireAuth(req, res);
    if (!user) return;
    const b = req.body ?? {};
    const fullName = String(b.fullName ?? user.fullName).trim();
    const mobile = String(b.mobile ?? user.mobile).trim();
    const city = String(b.city ?? user.city).trim();
    const pinCode = String(b.pinCode ?? user.pinCode).trim();
    if (!fullName || !isValidMobile(mobile) || !city) {
      res.status(400).json({ error: 'Please enter valid Name, Mobile, and City.' });
      return;
    }
    if (user.role !== 'ADMIN' && !PIN_RE.test(pinCode)) {
      res.status(400).json({ error: 'Please enter a valid 5/6-digit PIN Code.' });
      return;
    }

    user.fullName = fullName;
    user.mobile = mobile;
    user.gender = String(b.gender ?? user.gender);
    user.city = city;
    if (b.dob !== undefined) user.dob = b.dob ? String(b.dob).trim() : null;
    if (b.address !== undefined) user.address = String(b.address).trim();
    if (b.state !== undefined) user.state = String(b.state).trim();
    if (b.pinCode !== undefined) user.pinCode = pinCode;

    if (user.role === 'DONOR') {
      const d = store.donorDetails.find((x) => x.userId === user.userId);
      if (d) {
        if (BLOOD_GROUPS.includes(b.bloodGroup as BloodGroup)) d.bloodGroup = b.bloodGroup;
        if (b.availabilityStatus === 'Available to Donate' || b.availabilityStatus === 'Unavailable') {
          d.availabilityStatus = b.availabilityStatus;
        }
        if (b.lastDonationDate !== undefined) {
          const ld = b.lastDonationDate ? String(b.lastDonationDate).trim() : null;
          if (ld && !ISO_DATE_RE.test(ld)) {
            res.status(400).json({ error: 'Invalid Last Donation Date format.' });
            return;
          }
          d.lastDonationDate = ld;
        }
      }
      res.json({ profile: store.getDonorProfile(user.userId), user: stripPassword(user) });
      return;
    }

    if (user.role === 'SEEKER') {
      const s = store.seekerDetails.find((x) => x.userId === user.userId);
      if (s && b.hospitalName !== undefined) {
        s.hospitalName = String(b.hospitalName).trim();
      }
      res.json({ profile: store.getSeekerProfile(user.userId), user: stripPassword(user) });
      return;
    }

    const a = store.adminDetails.find((x) => x.userId === user.userId);
    if (a) {
      if (b.department !== undefined) a.department = String(b.department).trim();
      if (b.designation !== undefined) a.designation = String(b.designation).trim();
    }
    res.json({ profile: store.getAdminProfile(user.userId), user: stripPassword(user) });
  });

  // ─── Dashboard Summary ──────────────────────────────────────────────────────
  app.get('/api/dashboard', (req, res) => {
    const user = requireAuth(req, res);
    if (!user) return;
    const totalDonors = store.donorDetails.length;
    const availableDonors = store.donorDetails.filter((d) => {
      const u = store.findUserById(d.userId);
      return u && u.status === 'Active' && d.availabilityStatus === 'Available to Donate';
    }).length;
    const totalSeekers = store.seekerDetails.length;
    const totalBloodRequests = store.bloodRequests.filter((r) => r.status !== 'Cancelled').length;
    const totalDonations = store.donations.length;
    const upcomingCamps = store.getCampViews(user.userId).filter((c) => c.status !== 'Completed');
    const latestUrgent =
      store.bloodRequests.find((r) => r.urgency === 'Emergency' && (r.status === 'Pending' || r.status === 'In Progress')) ??
      store.bloodRequests.find((r) => r.status === 'Pending' || r.status === 'In Progress') ??
      null;
    const totalStockUnits = store.bloodstock.reduce((sum, s) => sum + s.unitsAvailable, 0);

    const myRequests = store.bloodRequests.filter((r) => r.requesterUserId === user.userId);

    res.json({
      totalDonors,
      availableDonors,
      totalSeekers,
      bloodRequests: totalBloodRequests,
      donations: totalDonations,
      upcomingCampsCount: upcomingCamps.length,
      nextCamp: upcomingCamps[0] ?? null,
      latestUrgent,
      totalStockUnits,
      myRequestsCount: myRequests.length,
      myCompletedCount: myRequests.filter((r) => r.status === 'Completed').length,
      myPendingCount: myRequests.filter((r) => r.status === 'Pending').length,
    });
  });

  // ─── Find Donors (Shared) ───────────────────────────────────────────────────
  app.get('/api/donors/search', (req, res) => {
    const user = requireAuth(req, res);
    if (!user) return;
    const bloodGroup = String(req.query.bloodGroup ?? '').trim();
    const city = String(req.query.city ?? '').trim().toLowerCase();
    const limit = Number(req.query.limit ?? 0);

    let results = store.donorDetails
      .map((d) => store.getDonorProfile(d.userId))
      .filter((dp): dp is NonNullable<typeof dp> => dp !== null)
      .filter((dp) => dp.user.status === 'Active' && dp.user.privacyPublicProfile && dp.availabilityStatus === 'Available to Donate');

    if (bloodGroup && bloodGroup !== 'Select Blood Group' && bloodGroup !== 'All') {
      results = results.filter((dp) => dp.bloodGroup === bloodGroup);
    }
    if (city) {
      results = results.filter((dp) => dp.user.city.toLowerCase().includes(city));
    }
    if (limit > 0) {
      results = results.slice(0, limit);
    }
    res.json({ donors: results });
  });

  // ─── Blood Requests ─────────────────────────────────────────────────────────
  app.get('/api/requests', (req, res) => {
    const user = requireAuth(req, res);
    if (!user) return;
    const mine = req.query.mine === 'true';
    const limit = Number(req.query.limit ?? 0);
    let items = [...store.bloodRequests].sort((a, b) => b.createdAt.localeCompare(a.createdAt));
    if (mine) {
      items = items.filter((r) => r.requesterUserId === user.userId);
    }
    if (limit > 0) {
      items = items.slice(0, limit);
    }
    const latestUrgent =
      store.bloodRequests.find((r) => r.urgency === 'Emergency' && (r.status === 'Pending' || r.status === 'In Progress')) ??
      null;
    res.json({ requests: items, latestUrgent });
  });

  app.post('/api/requests', (req, res) => {
    const user = requireAuth(req, res);
    if (!user) return;
    const b = req.body ?? {};
    const patientName = String(b.patientName ?? '').trim();
    const bloodGroup = String(b.bloodGroup ?? 'O+') as BloodGroup;
    const hospitalName = String(b.hospitalName ?? '').trim();
    const city = String(b.city ?? user.city).trim();
    const unitsRequired = Number(b.unitsRequired ?? 1);
    const requiredDate = String(b.requiredDate ?? '').trim();
    const urgency = (b.urgency === 'Emergency' ? 'Emergency' : 'Normal') as RequestUrgency;
    const notes = String(b.notes ?? '').trim();

    if (!patientName || !hospitalName || !city || !ISO_DATE_RE.test(requiredDate) || !BLOOD_GROUPS.includes(bloodGroup)) {
      res.status(400).json({ error: 'Please fill all required fields with a valid date.' });
      return;
    }

    const created = store.createBloodRequest({
      requesterUserId: user.userId,
      patientName,
      bloodGroup,
      hospitalName,
      city,
      unitsRequired,
      requiredDate,
      urgency,
      notes,
    });
    res.status(201).json({ request: created });
  });

  app.post('/api/requests/:id/respond', (req, res) => {
    const user = requireAuth(req, res);
    if (!user) return;
    const id = Number(req.params.id);
    const action = String(req.body?.action ?? '');
    if (action !== 'In Progress' && action !== 'Completed') {
      res.status(400).json({ error: 'Invalid action.' });
      return;
    }
    try {
      const updated = store.updateRequestStatus(id, action, user.userId);
      res.json({ request: updated });
    } catch (err) {
      const msg = (err as Error).message;
      res.status(msg.includes('not found') ? 404 : 400).json({ error: msg });
    }
  });

  app.post('/api/requests/:id/cancel', (req, res) => {
    const user = requireAuth(req, res);
    if (!user) return;
    const id = Number(req.params.id);
    const target = store.bloodRequests.find((r) => r.requestId === id);
    if (!target) {
      res.status(404).json({ error: 'Request not found.' });
      return;
    }
    if (target.requesterUserId !== user.userId && user.role !== 'ADMIN') {
      res.status(403).json({ error: 'You can only cancel your own requests.' });
      return;
    }
    if (target.status !== 'Pending' && target.status !== 'In Progress') {
      res.status(400).json({ error: 'Only Pending or In Progress requests can be cancelled.' });
      return;
    }
    target.status = 'Cancelled';
    res.json({ request: target });
  });

  // ─── Announcements & Camps ──────────────────────────────────────────────────
  app.get('/api/announcements', (req, res) => {
    const user = requireAuth(req, res);
    if (!user) return;
    res.json({ announcements: store.announcements.slice(0, 20) });
  });

  app.get('/api/camps', (req, res) => {
    const user = requireAuth(req, res);
    if (!user) return;
    const includeAll = req.query.all === 'true' && user.role === 'ADMIN';
    let camps = store.getCampViews(user.userId);
    if (!includeAll) {
      camps = camps.filter((c) => c.status !== 'Completed');
    }
    res.json({ camps });
  });

  app.post('/api/camps/:id/register', (req, res) => {
    const user = requireAuth(req, res);
    if (!user) return;
    const campId = Number(req.params.id);
    const camp = store.donationCamps.find((c) => c.campId === campId);
    if (!camp) {
      res.status(404).json({ error: 'Camp not found.' });
      return;
    }
    if (camp.status !== 'Registration Open') {
      res.status(400).json({ error: 'Registration is closed for this camp.' });
      return;
    }
    const exists = store.campRegistrations.some((r) => r.campId === campId && r.userId === user.userId);
    if (exists) {
      res.json({ alreadyRegistered: true, message: 'You are already registered for this camp.' });
      return;
    }
    store.campRegistrations.push({
      registrationId: store.nextRegistrationId(),
      campId,
      userId: user.userId,
      registeredAt: new Date().toISOString(),
    });
    res.status(201).json({ alreadyRegistered: false, message: `Registered successfully for ${camp.campName}!` });
  });

  // ─── Admin Routes ───────────────────────────────────────────────────────────
  app.get('/api/admin/donors', (req, res) => {
    const admin = requireAdmin(req, res);
    if (!admin) return;
    const q = String(req.query.q ?? '').trim().toLowerCase();
    const page = Math.max(1, Number(req.query.page ?? 1));
    const pageSize = Math.max(1, Math.min(50, Number(req.query.pageSize ?? 8)));

    let all = store.donorDetails
      .map((d) => store.getDonorProfile(d.userId))
      .filter((dp): dp is NonNullable<typeof dp> => dp !== null)
      .sort((a, b) => b.donorId - a.donorId);

    if (q) {
      all = all.filter(
        (dp) =>
          dp.donorCode.toLowerCase().includes(q) ||
          dp.user.fullName.toLowerCase().includes(q) ||
          dp.bloodGroup.toLowerCase().includes(q) ||
          dp.user.city.toLowerCase().includes(q) ||
          dp.user.mobile.toLowerCase().includes(q)
      );
    }
    const total = all.length;
    const totalPages = Math.max(1, Math.ceil(total / pageSize));
    const safePage = Math.min(page, totalPages);
    const items = all.slice((safePage - 1) * pageSize, safePage * pageSize);
    res.json({ items, total, page: safePage, pageSize, totalPages });
  });

  app.get('/api/admin/seekers', (req, res) => {
    const admin = requireAdmin(req, res);
    if (!admin) return;
    const q = String(req.query.q ?? '').trim().toLowerCase();
    const page = Math.max(1, Number(req.query.page ?? 1));
    const pageSize = Math.max(1, Math.min(50, Number(req.query.pageSize ?? 8)));

    let all = store.seekerDetails
      .map((s) => store.getSeekerProfile(s.userId))
      .filter((sp): sp is NonNullable<typeof sp> => sp !== null)
      .sort((a, b) => b.seekerId - a.seekerId);

    if (q) {
      all = all.filter(
        (sp) =>
          sp.seekerCode.toLowerCase().includes(q) ||
          sp.user.fullName.toLowerCase().includes(q) ||
          sp.bloodGroupRequired.toLowerCase().includes(q) ||
          sp.user.city.toLowerCase().includes(q) ||
          sp.hospitalName.toLowerCase().includes(q) ||
          sp.user.mobile.toLowerCase().includes(q)
      );
    }
    const total = all.length;
    const totalPages = Math.max(1, Math.ceil(total / pageSize));
    const safePage = Math.min(page, totalPages);
    const items = all.slice((safePage - 1) * pageSize, safePage * pageSize);
    res.json({ items, total, page: safePage, pageSize, totalPages });
  });

  app.patch('/api/admin/users/:id/status', (req, res) => {
    const admin = requireAdmin(req, res);
    if (!admin) return;
    const userId = Number(req.params.id);
    const user = store.findUserById(userId);
    if (!user) {
      res.status(404).json({ error: 'User not found.' });
      return;
    }
    const nextStatus: AccountStatus = req.body?.status === 'Inactive' ? 'Inactive' : 'Active';
    user.status = nextStatus;
    res.json({ user: stripPassword(user) });
  });

  app.delete('/api/admin/users/:id', (req, res) => {
    const admin = requireAdmin(req, res);
    if (!admin) return;
    const userId = Number(req.params.id);
    if (userId === admin.userId) {
      res.status(400).json({ error: 'Cannot delete the currently logged-in admin account.' });
      return;
    }
    store.deleteUser(userId);
    res.json({ ok: true });
  });

  app.get('/api/admin/bloodstock', (req, res) => {
    const admin = requireAdmin(req, res);
    if (!admin) return;
    const stock = BLOOD_GROUPS.map(
      (bg) =>
        store.bloodstock.find((s) => s.bloodGroup === bg) ?? {
          stockId: 0,
          bloodGroup: bg,
          unitsAvailable: 0,
          lastUpdated: new Date().toISOString(),
        }
    );
    const totalUnits = stock.reduce((sum, s) => sum + s.unitsAvailable, 0);
    res.json({ stock, totalUnits });
  });

  app.post('/api/admin/bloodstock/adjust', (req, res) => {
    const admin = requireAdmin(req, res);
    if (!admin) return;
    const bloodGroup = String(req.body?.bloodGroup ?? '') as BloodGroup;
    const mode = String(req.body?.mode ?? '').toUpperCase();
    const units = Math.floor(Number(req.body?.units ?? 0));

    const item = store.bloodstock.find((s) => s.bloodGroup === bloodGroup);
    if (!item) {
      res.status(400).json({ error: 'Invalid blood group.' });
      return;
    }
    if (Number.isNaN(units) || units < 0) {
      res.status(400).json({ error: 'Units must be a non-negative integer.' });
      return;
    }

    if (mode === 'ADD') {
      item.unitsAvailable += units;
    } else if (mode === 'UPDATE') {
      item.unitsAvailable = units;
    } else if (mode === 'REMOVE') {
      if (item.unitsAvailable < units) {
        res.status(400).json({ error: `Cannot remove ${units} units; only ${item.unitsAvailable} units available for ${bloodGroup}.` });
        return;
      }
      item.unitsAvailable -= units;
    } else {
      res.status(400).json({ error: 'Invalid stock operation.' });
      return;
    }
    item.lastUpdated = new Date().toISOString();
    const stock = BLOOD_GROUPS.map((bg) => store.bloodstock.find((s) => s.bloodGroup === bg)!);
    const totalUnits = stock.reduce((sum, s) => sum + s.unitsAvailable, 0);
    res.json({ stock, totalUnits });
  });

  app.post('/api/admin/camps', (req, res) => {
    const admin = requireAdmin(req, res);
    if (!admin) return;
    const b = req.body ?? {};
    const campName = String(b.campName ?? '').trim();
    const campDate = String(b.campDate ?? '').trim();
    const campTime = String(b.campTime ?? '').trim();
    const location = String(b.location ?? '').trim();
    const city = String(b.city ?? '').trim();
    const status = (['Registration Open', 'Closed', 'Completed'].includes(b.status) ? b.status : 'Registration Open') as CampStatus;
    const description = String(b.description ?? '').trim();
    const imagePath = isValidImageUrlOrData(b.imagePath) ? b.imagePath : '/assets/illustrations/camp_photo.jpg';

    if (!campName || !ISO_DATE_RE.test(campDate) || !campTime || !location || !city) {
      res.status(400).json({ error: 'Please fill all required camp fields with a valid date.' });
      return;
    }
    const campId = store.nextCampId();
    const newCamp = {
      campId,
      campName,
      campDate,
      campTime,
      location,
      city,
      description,
      imagePath,
      status,
      createdBy: admin.userId,
      createdAt: new Date().toISOString(),
    };
    store.donationCamps.unshift(newCamp);
    store.addNotification('Donation Camp Alert', `${campName} scheduled on ${campDate} at ${location}, ${city}`, 'Donation Camp Alert');
    store.addAnnouncement({
      title: 'Blood Donation Camp',
      category: 'Camp',
      bloodGroup: null,
      location: `${location}, ${city}`,
      details: `${campName}\n${campDate} • ${campTime}`,
      postedDate: new Date().toISOString().slice(0, 10),
      campId,
    });
    res.status(201).json({ camp: { ...newCamp, registeredCount: 0, isRegistered: false } });
  });

  app.put('/api/admin/camps/:id', (req, res) => {
    const admin = requireAdmin(req, res);
    if (!admin) return;
    const campId = Number(req.params.id);
    const camp = store.donationCamps.find((c) => c.campId === campId);
    if (!camp) {
      res.status(404).json({ error: 'Camp not found.' });
      return;
    }
    const b = req.body ?? {};
    const campName = String(b.campName ?? camp.campName).trim();
    const campDate = String(b.campDate ?? camp.campDate).trim();
    const campTime = String(b.campTime ?? camp.campTime).trim();
    const location = String(b.location ?? camp.location).trim();
    const city = String(b.city ?? camp.city).trim();
    if (!campName || !ISO_DATE_RE.test(campDate) || !campTime || !location || !city) {
      res.status(400).json({ error: 'Please fill all required camp fields with a valid date.' });
      return;
    }
    camp.campName = campName;
    camp.campDate = campDate;
    camp.campTime = campTime;
    camp.location = location;
    camp.city = city;
    if (['Registration Open', 'Closed', 'Completed'].includes(b.status)) {
      camp.status = b.status as CampStatus;
    }
    if (b.description !== undefined) camp.description = String(b.description).trim();
    if (b.imagePath && isValidImageUrlOrData(b.imagePath)) camp.imagePath = b.imagePath;
    res.json({ camp });
  });

  app.delete('/api/admin/camps/:id', (req, res) => {
    const admin = requireAdmin(req, res);
    if (!admin) return;
    const campId = Number(req.params.id);
    store.donationCamps = store.donationCamps.filter((c) => c.campId !== campId);
    store.campRegistrations = store.campRegistrations.filter((r) => r.campId !== campId);
    store.announcements = store.announcements.filter((a) => a.campId !== campId);
    res.json({ ok: true });
  });

  app.get('/api/admin/camps/:id/participants', (req, res) => {
    const admin = requireAdmin(req, res);
    if (!admin) return;
    const campId = Number(req.params.id);
    const participants = store.campRegistrations
      .filter((r) => r.campId === campId)
      .map((r) => {
        const u = store.findUserById(r.userId);
        return u ? { userId: u.userId, fullName: u.fullName, email: u.email, role: u.role, mobile: u.mobile, registeredAt: r.registeredAt } : null;
      })
      .filter(Boolean);
    res.json({ participants });
  });

  app.post('/api/admin/camps/:id/enroll', (req, res) => {
    const admin = requireAdmin(req, res);
    if (!admin) return;
    const campId = Number(req.params.id);
    const camp = store.donationCamps.find((c) => c.campId === campId);
    if (!camp) {
      res.status(404).json({ error: 'Camp not found.' });
      return;
    }
    const email = String(req.body?.email ?? '').trim();
    const user = store.findUserByEmail(email);
    if (!user) {
      res.status(404).json({ error: 'No user found with that email.' });
      return;
    }
    const exists = store.campRegistrations.some((r) => r.campId === campId && r.userId === user.userId);
    if (exists) {
      res.json({ alreadyRegistered: true, message: 'User is already registered.' });
      return;
    }
    store.campRegistrations.push({
      registrationId: store.nextRegistrationId(),
      campId,
      userId: user.userId,
      registeredAt: new Date().toISOString(),
    });
    res.status(201).json({ alreadyRegistered: false, message: 'Participant enrolled!' });
  });

  app.get('/api/admin/notifications', (req, res) => {
    const admin = requireAdmin(req, res);
    if (!admin) return;
    const limit = Number(req.query.limit ?? 8);
    const items = store.notifications.slice(0, limit);
    const unreadCount = store.notifications.filter((n) => !n.isRead).length;
    res.json({ notifications: items, unreadCount });
  });

  app.post('/api/admin/notifications/mark-read', (req, res) => {
    const admin = requireAdmin(req, res);
    if (!admin) return;
    for (const n of store.notifications) {
      n.isRead = true;
    }
    res.json({ ok: true });
  });

  app.post('/api/admin/notifications/broadcast', (req, res) => {
    const admin = requireAdmin(req, res);
    if (!admin) return;
    const title = String(req.body?.title ?? '').trim();
    const message = String(req.body?.message ?? '').trim();
    const category = (['Urgent Blood Request', 'Donation Camp Alert', 'System Update'].includes(req.body?.category)
      ? req.body.category
      : 'System Update') as 'Urgent Blood Request' | 'Donation Camp Alert' | 'System Update';
    if (!title || !message) {
      res.status(400).json({ error: 'Title and message are required.' });
      return;
    }
    store.addNotification(title, message, category);
    res.status(201).json({ ok: true });
  });

  app.get('/api/admin/reports', (req, res) => {
    const admin = requireAdmin(req, res);
    if (!admin) return;
    const type = String(req.query.type ?? 'Donor Report');
    const report = store.generateReport(type);
    res.json({ report });
  });

  app.get('/api/admin/reports/export', (req, res) => {
    const admin = requireAdmin(req, res);
    if (!admin) return;
    const type = String(req.query.type ?? 'Donor Report');
    const report = store.generateReport(type);
    const lines = [
      report.columns.map(csvEscape).join(','),
      ...report.rows.map((r) => r.map(csvEscape).join(',')),
    ];
    const filename = `${report.reportTitle.toLowerCase().replace(/\s+/g, '_')}.csv`;
    res.setHeader('Content-Type', 'text/csv; charset=utf-8');
    res.setHeader('Content-Disposition', `attachment; filename="${filename}"`);
    res.send(`\uFEFF${lines.join('\n')}`);
  });

  // ─── API 404 & Error Handler ────────────────────────────────────────────────
  app.use('/api', (_req, res) => {
    res.status(404).json({ error: 'API endpoint not found.' });
  });

  app.use((err: unknown, _req: express.Request, res: express.Response, _next: express.NextFunction) => {
    console.error('Unhandled server error:', err);
    if (res.headersSent) return;
    const status = typeof (err as { status?: unknown })?.status === 'number' ? (err as { status: number }).status : 500;
    const message =
      status === 400
        ? 'Invalid request payload.'
        : 'An unexpected server error occurred. Please try again.';
    res.status(status).json({ error: message });
  });

  // ─── Frontend Serving ───────────────────────────────────────────────────────
  const isProd = process.env.NODE_ENV === 'production';
  if (!isProd) {
    const vite = await createViteServer({
      server: { middlewareMode: true, hmr: false, ws: false },
      appType: 'spa',
    });
    app.use(vite.middlewares);
  } else {
    const distPath = path.resolve(__dirname, 'dist');
    app.use(express.static(distPath));
    app.use((_req, res) => {
      res.sendFile(path.join(distPath, 'index.html'));
    });
  }

  const port = Number(process.env.PORT ?? 3000);
  app.listen(port, '0.0.0.0', () => {
    console.log(`Smart Blood Donor Finder running on http://0.0.0.0:${port}`);
  });
}

startServer().catch((err) => {
  console.error('Failed to start server:', err);
  process.exit(1);
});
