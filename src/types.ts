export type UserRole = 'DONOR' | 'SEEKER' | 'ADMIN';
export type AccountStatus = 'Active' | 'Inactive';
export type BloodGroup = 'A+' | 'A-' | 'B+' | 'B-' | 'AB+' | 'AB-' | 'O+' | 'O-';
export type AvailabilityStatus = 'Available to Donate' | 'Unavailable';
export type RequestUrgency = 'Emergency' | 'Normal';
export type RequestStatus = 'Pending' | 'In Progress' | 'Completed' | 'Cancelled';
export type CampStatus = 'Registration Open' | 'Closed' | 'Completed';
export type NotificationCategory = 'Urgent Blood Request' | 'Donation Camp Alert' | 'System Update';
export type AnnouncementCategory = 'Emergency' | 'Camp' | 'Awareness';

export const BLOOD_GROUPS: BloodGroup[] = ['A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-'];

export interface User {
  userId: number;
  fullName: string;
  email: string;
  role: UserRole;
  dob: string | null;
  gender: string;
  mobile: string;
  address: string;
  city: string;
  state: string;
  pinCode: string;
  profileImage: string | null;
  status: AccountStatus;
  notifyEmail: boolean;
  notifyUrgent: boolean;
  privacyPublicProfile: boolean;
  createdAt: string;
}

export interface DonorProfile {
  donorId: number;
  userId: number;
  donorCode: string;
  bloodGroup: BloodGroup;
  lastDonationDate: string | null;
  availabilityStatus: AvailabilityStatus;
  totalDonations: number;
  nextEligibleDate: string | null;
  user: User;
}

export interface SeekerProfile {
  seekerId: number;
  userId: number;
  seekerCode: string;
  bloodGroupRequired: BloodGroup;
  hospitalName: string;
  patientName: string;
  unitsRequired: number;
  requiredDate: string | null;
  totalRequests: number;
  lastRequestDate: string | null;
  user: User;
}

export interface AdminProfile {
  adminId: number;
  userId: number;
  adminCode: string;
  department: string;
  designation: string;
  joinedDate: string;
  user: User;
}

export interface BloodRequest {
  requestId: number;
  requestCode: string;
  requesterUserId: number;
  patientName: string;
  bloodGroup: BloodGroup;
  hospitalName: string;
  city: string;
  unitsRequired: number;
  requiredDate: string;
  urgency: RequestUrgency;
  status: RequestStatus;
  notes: string;
  createdAt: string;
}

export interface BloodStock {
  stockId: number;
  bloodGroup: BloodGroup;
  unitsAvailable: number;
  lastUpdated: string;
}

export interface DonationCamp {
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
  registeredCount: number;
  isRegistered?: boolean;
}

export interface NotificationItem {
  notificationId: number;
  userId: number | null;
  title: string;
  message: string;
  category: NotificationCategory;
  isRead: boolean;
  createdAt: string;
}

export interface Announcement {
  announcementId: number;
  title: string;
  category: AnnouncementCategory;
  bloodGroup: string | null;
  location: string | null;
  details: string;
  postedDate: string;
  campId: number | null;
}

export interface DonationRecord {
  donationId: number;
  donorUserId: number;
  requestId: number | null;
  campId: number | null;
  bloodGroup: BloodGroup;
  units: number;
  donationDate: string;
  location: string;
}

export interface ReportData {
  reportTitle: string;
  summaryLine: string;
  columns: string[];
  rows: string[][];
  chartSeries: { label: string; value: number }[];
}

export interface PagedResult<T> {
  items: T[];
  total: number;
  page: number;
  pageSize: number;
  totalPages: number;
}
