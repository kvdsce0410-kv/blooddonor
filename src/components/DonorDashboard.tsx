import React, { useEffect, useState } from 'react';
import {
  AlertTriangle,
  Calendar,
  Droplet,
  Edit3,
  Heart,
  Home,
  MapPin,
  Megaphone,
  Plus,
  Search,
  Settings,
  Tent,
  User as UserIcon,
} from 'lucide-react';
import { BLOOD_GROUPS } from '../types';
import type { BloodGroup, BloodRequest, DonationCamp, DonorProfile, User } from '../types';
import { apiRequest } from '../lib/api';
import { formatDisplayDate, formatNumericDate, readImageFileAsDataUrl } from '../lib/format';
import { AnnouncementsPanel, FindDonorsPanel, InfoRow, SettingsPanel, UpcomingCampsPanel } from './SharedPanels';
import { AvatarCircle, EcgWave, EmptyState, ErrorBanner, LogoutModal, Modal, NewRequestModal, Sidebar, StatCard, StatusBadge, TopHeaderBar } from './ui';
import type { NavItemDef } from './ui';

interface DashboardSummary {
  totalDonors: number;
  bloodRequests: number;
  donations: number;
  upcomingCampsCount: number;
  nextCamp: DonationCamp | null;
  latestUrgent: BloodRequest | null;
}

export const DonorDashboard: React.FC<{
  user: User;
  onUserUpdated: (user: User) => void;
  onLoggedOut: () => void;
}> = ({ user, onUserUpdated, onLoggedOut }) => {
  const [activeKey, setActiveKey] = useState('Dashboard');
  const [logoutOpen, setLogoutOpen] = useState(false);
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  const navItems: NavItemDef[] = [
    { key: 'Dashboard', label: 'Dashboard', icon: <Home size={17} />, section: 'Overview' },
    { key: 'Find Blood Donors', label: 'Find Blood Donors', icon: <Search size={17} />, section: 'Overview' },
    { key: 'Blood Requests', label: 'Blood Requests', icon: <Droplet size={17} />, section: 'Overview' },
    { key: 'Announcements', label: 'Announcements', icon: <Megaphone size={17} />, section: 'Community' },
    { key: 'Upcoming Camps', label: 'Upcoming Camps', icon: <Tent size={17} />, section: 'Community' },
    { key: 'My Profile', label: 'My Profile', icon: <UserIcon size={17} />, section: 'Account' },
    { key: 'Settings', label: 'Settings', icon: <Settings size={17} />, section: 'Account' },
  ];

  const headerMeta: Record<string, { title: string; icon: React.ReactNode }> = {
    Dashboard: { title: 'Dashboard', icon: <Home size={22} /> },
    'My Profile': { title: 'My Profile', icon: <UserIcon size={22} /> },
    'Find Blood Donors': { title: 'Find Blood Donors', icon: <Search size={22} /> },
    'Blood Requests': { title: 'Blood Requests', icon: <Droplet size={22} /> },
    Announcements: { title: 'Important Announcements', icon: <Megaphone size={22} /> },
    'Upcoming Camps': { title: 'Upcoming Donation Camps', icon: <Tent size={22} /> },
    Settings: { title: 'Settings', icon: <Settings size={22} /> },
  };

  return (
    <div className="min-h-screen flex pink-wave-bg">
      <Sidebar
        items={navItems}
        activeKey={activeKey}
        user={user}
        mobileOpen={mobileMenuOpen}
        onMobileClose={() => setMobileMenuOpen(false)}
        onNavigate={setActiveKey}
        onLogoutClick={() => setLogoutOpen(true)}
      />
      <div className="flex-1 min-w-0 flex flex-col">
        <TopHeaderBar
          icon={headerMeta[activeKey].icon}
          title={headerMeta[activeKey].title}
          onOpenMenu={() => setMobileMenuOpen(true)}
        />
        <main className="flex-1 px-4 sm:px-6 pb-8 pt-4 lg:pt-1 overflow-y-auto">
          {activeKey === 'Dashboard' && <DonorHome user={user} onNavigate={setActiveKey} />}
          {activeKey === 'My Profile' && <DonorProfileView onUserUpdated={onUserUpdated} />}
          {activeKey === 'Find Blood Donors' && <FindDonorsPanel />}
          {activeKey === 'Blood Requests' && <DonorRequestsView user={user} />}
          {activeKey === 'Announcements' && <AnnouncementsPanel onNavigateToCamps={() => setActiveKey('Upcoming Camps')} />}
          {activeKey === 'Upcoming Camps' && <UpcomingCampsPanel />}
          {activeKey === 'Settings' && (
            <SettingsPanel
              adminMode={false}
              user={user}
              onUserUpdated={onUserUpdated}
              onLogoutClick={() => setLogoutOpen(true)}
              onAccountDeleted={onLoggedOut}
            />
          )}
        </main>
      </div>
      <LogoutModal
        open={logoutOpen}
        onCancel={() => setLogoutOpen(false)}
        onConfirm={async () => {
          setLogoutOpen(false);
          onLoggedOut();
        }}
      />
    </div>
  );
};

const DonorHome: React.FC<{ user: User; onNavigate: (key: string) => void }> = ({ user, onNavigate }) => {
  const [data, setData] = useState<DashboardSummary | null>(null);
  const [urgentModal, setUrgentModal] = useState(false);
  const [toast, setToast] = useState('');
  const [error, setError] = useState('');

  const load = async () => {
    setError('');
    try {
      const res = await apiRequest<DashboardSummary>('/api/dashboard');
      setData(res);
    } catch (err) {
      setError((err as Error).message);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleQuickCampReg = async () => {
    if (!data?.nextCamp) {
      onNavigate('Upcoming Camps');
      return;
    }
    setError('');
    try {
      const res = await apiRequest<{ message: string }>(`/api/camps/${data.nextCamp.campId}/register`, {
        method: 'POST',
      });
      setToast(res.message);
      load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  const urgent = data?.latestUrgent;
  const camp = data?.nextCamp;

  return (
    <div className="space-y-5">
      {/* Hero */}
      <div className="flex flex-wrap items-center justify-between gap-4 relative">
        <div>
          <h2 className="text-[26px] font-bold text-[#191919] leading-tight flex items-center gap-2.5">
            Welcome back, {user.fullName}!
            <Heart size={22} fill="#E50920" stroke="#E50920" />
          </h2>
          <p className="text-sm text-[#66666E] mt-1">Together we can save lives</p>
        </div>
        <EcgWave className="hidden xl:block w-44 h-10" />
        <div className="flex items-center gap-3">
          <img src="/assets/illustrations/blood_drop_raw.jpg" alt="" className="w-14 h-16 object-contain mix-blend-multiply" />
          <div className="text-lg font-bold text-[#B80016] leading-tight">
            Donate Blood
            <br />
            Save Lives
          </div>
        </div>
      </div>

      <ErrorBanner message={error} onRetry={load} onDismiss={() => setError('')} />

      {toast && (
        <div className="p-3 rounded-xl bg-[#EEFBF3] border border-[#BFE7CD] text-xs font-semibold text-[#159447] flex justify-between gap-2">
          <span>{toast}</span>
          <button type="button" onClick={() => setToast('')} className="underline cursor-pointer shrink-0">Dismiss</button>
        </div>
      )}

      {/* KPI Row */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard icon={<UserIcon size={24} />} label="Total Donors" value={data?.totalDonors ?? 0} valueColor="#159447" />
        <StatCard icon={<Droplet size={24} />} label="Blood Requests" value={data?.bloodRequests ?? 0} />
        <StatCard icon={<Heart size={24} />} label="Donations" value={data?.donations ?? 0} />
        <StatCard icon={<Tent size={24} />} label="Upcoming Camps" value={data?.upcomingCampsCount ?? 0} />
      </div>

      {/* Announcements Header */}
      <div className="flex items-center justify-between pt-1">
        <h3 className="text-base font-bold text-[#191919]">Important Announcements</h3>
        <button type="button" onClick={() => onNavigate('Announcements')} className="text-xs font-bold text-[#E50920] hover:underline cursor-pointer">
          View All →
        </button>
      </div>

      {/* Two Highlight Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        <div className="rounded-2xl bg-[#FFF5F6] border border-[#F1D4D8] p-5 flex flex-col justify-between gap-4">
          <div>
            <div className="flex items-center gap-2">
              <AlertTriangle size={18} className="text-[#E50920]" />
              <span className="text-base font-bold text-[#191919]">Urgent Blood Required</span>
              <StatusBadge status="Emergency" />
            </div>
            <div className="mt-3 text-sm text-[#191919] space-y-1">
              {urgent ? (
                <>
                  <div><strong>Blood Group : {urgent.bloodGroup}</strong></div>
                  <div>Location : {urgent.hospitalName}, {urgent.city}</div>
                </>
              ) : (
                <div className="text-[#66666E]">No active emergency blood requests at the moment.</div>
              )}
            </div>
          </div>
          <button
            type="button"
            onClick={() => (urgent ? setUrgentModal(true) : onNavigate('Blood Requests'))}
            className="w-full h-10 rounded-xl bg-[#E50920] hover:bg-[#CC081C] text-white text-sm font-bold cursor-pointer"
          >
            {urgent ? 'View Details' : 'Open Blood Requests'}
          </button>
        </div>

        <div className="rounded-2xl bg-[#EEFBF3] border border-[#BFE7CD] p-5 flex flex-col justify-between gap-4">
          <div>
            <div className="flex items-center gap-2">
              <Tent size={18} className="text-[#159447]" />
              <span className="text-base font-bold text-[#191919]">Upcoming Camp</span>
            </div>
            <div className="mt-3 text-sm text-[#191919] space-y-1">
              {camp ? (
                <>
                  <div><strong>{formatDisplayDate(camp.campDate)} • {camp.campTime}</strong></div>
                  <div>{camp.location}, {camp.city}</div>
                </>
              ) : (
                <div className="text-[#66666E]">No upcoming camps scheduled yet.</div>
              )}
            </div>
          </div>
          <button
            type="button"
            disabled={Boolean(camp?.isRegistered)}
            onClick={handleQuickCampReg}
            className="w-full h-10 rounded-xl bg-[#159447] hover:bg-[#117a3a] disabled:opacity-70 text-white text-sm font-bold cursor-pointer"
          >
            {camp ? (camp.isRegistered ? 'Registered' : 'Register Now') : 'View Camps'}
          </button>
        </div>
      </div>

      {/* Footer Banner */}
      <div className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm px-6 py-3.5 flex items-center justify-center gap-3 text-sm font-bold text-[#191919]">
        <Heart size={18} fill="#E50920" stroke="#E50920" />
        Your one donation can save up to 3 lives
        <Heart size={18} fill="#E50920" stroke="#E50920" />
      </div>

      <Modal open={urgentModal} title="Urgent Blood Request" onClose={() => setUrgentModal(false)} maxWidthClass="max-w-md">
        {urgent && (
          <div className="space-y-2.5 text-sm">
            <InfoRow k="Patient" v={urgent.patientName} />
            <InfoRow k="Blood Group" v={urgent.bloodGroup} />
            <InfoRow k="Hospital" v={`${urgent.hospitalName}, ${urgent.city}`} />
            <InfoRow k="Units Required" v={String(urgent.unitsRequired)} />
            <InfoRow k="Required Date" v={formatDisplayDate(urgent.requiredDate)} />
            <InfoRow k="Status" v={urgent.status} />
          </div>
        )}
      </Modal>
    </div>
  );
};

const DonorProfileView: React.FC<{ onUserUpdated: (user: User) => void }> = ({ onUserUpdated }) => {
  const [profile, setProfile] = useState<DonorProfile | null>(null);
  const [editOpen, setEditOpen] = useState(false);
  const [form, setForm] = useState<any>({});
  const [error, setError] = useState('');

  const load = async () => {
    setError('');
    try {
      const data = await apiRequest<{ profile: DonorProfile }>('/api/profile');
      setProfile(data.profile);
      if (data.profile) {
        onUserUpdated(data.profile.user);
        setForm({
          fullName: data.profile.user.fullName,
          dob: data.profile.user.dob || '',
          gender: data.profile.user.gender,
          mobile: data.profile.user.mobile,
          address: data.profile.user.address,
          city: data.profile.user.city,
          state: data.profile.user.state,
          pinCode: data.profile.user.pinCode,
          bloodGroup: data.profile.bloodGroup,
          availabilityStatus: data.profile.availabilityStatus,
          lastDonationDate: data.profile.lastDonationDate || '',
        });
      }
    } catch (err) {
      setError((err as Error).message);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handlePhoto = async (file: File) => {
    try {
      const dataUrl = await readImageFileAsDataUrl(file);
      const res = await apiRequest<{ user: User }>('/api/account/avatar', {
        method: 'PUT',
        body: JSON.stringify({ profileImage: dataUrl }),
      });
      onUserUpdated(res.user);
      load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    try {
      await apiRequest('/api/profile', {
        method: 'PUT',
        body: JSON.stringify(form),
      });
      setEditOpen(false);
      load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  if (!profile) {
    return error ? (
      <ErrorBanner message={error} onRetry={load} />
    ) : (
      <div className="bg-white rounded-2xl border border-[#F1D4D8] p-8 text-center text-sm text-[#66666E]">Loading profile...</div>
    );
  }

  return (
    <div className="space-y-4">
      <div className="flex justify-end">
        <button
          type="button"
          onClick={() => { setError(''); setEditOpen(true); }}
          className="px-4 h-9 rounded-xl bg-[#E50920] hover:bg-[#CC081C] text-white text-xs font-bold flex items-center gap-1.5 cursor-pointer"
        >
          <Edit3 size={14} /> Edit Profile
        </button>
      </div>

      <div className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-6 flex flex-wrap items-center gap-6">
        <AvatarCircle user={profile.user} size={106} editable onSelectImage={handlePhoto} />
        <div className="flex-1 min-w-[200px] space-y-1.5">
          <h2 className="text-xl font-bold text-[#191919]">{profile.user.fullName}</h2>
          <StatusBadge status={profile.availabilityStatus} />
          <div className="text-sm text-[#66666E] pt-1">Donor ID : {profile.donorCode}</div>
          <div className="text-base font-bold text-[#E50920]">Blood Group : {profile.bloodGroup}</div>
        </div>
        <img src="/assets/illustrations/blood_drop_raw.jpg" alt="" className="w-16 h-20 object-contain mix-blend-multiply hidden sm:block" />
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        <div className="space-y-4">
          <div className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-5 space-y-2.5 text-sm">
            <h3 className="text-base font-bold text-[#191919] flex items-center gap-2 mb-2">
              <UserIcon size={17} className="text-[#E50920]" /> Personal Details
            </h3>
            <InfoRow k="Date of Birth" v={formatNumericDate(profile.user.dob)} />
            <InfoRow k="Gender" v={profile.user.gender} />
            <InfoRow k="Mobile" v={profile.user.mobile} />
            <InfoRow k="Email" v={profile.user.email} />
          </div>
          <div className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-5 space-y-2.5 text-sm">
            <h3 className="text-base font-bold text-[#191919] flex items-center gap-2 mb-2">
              <MapPin size={17} className="text-[#E50920]" /> Address
            </h3>
            <InfoRow k="Street" v={profile.user.address} />
            <InfoRow k="City" v={profile.user.city} />
            <InfoRow k="State" v={profile.user.state} />
            <InfoRow k="PIN Code" v={profile.user.pinCode} />
          </div>
        </div>

        <div className="space-y-4">
          <div className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-5">
            <h3 className="text-base font-bold text-[#191919] flex items-center gap-2 mb-4">
              <Droplet size={17} className="text-[#E50920]" /> Donation Summary
            </h3>
            <div className="grid grid-cols-2 gap-4 text-center py-4">
              <div>
                <div className="text-2xl font-bold text-[#191919]">{profile.totalDonations}</div>
                <div className="text-xs text-[#66666E] mt-1">Total Donations</div>
              </div>
              <div>
                <div className="text-lg font-bold text-[#191919]">
                  {profile.lastDonationDate ? formatDisplayDate(profile.lastDonationDate) : 'No Record'}
                </div>
                <div className="text-xs text-[#66666E] mt-1">Last Donation</div>
              </div>
            </div>
          </div>

          <div className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-5">
            <h3 className="text-base font-bold text-[#191919] flex items-center gap-2 mb-3">
              <Calendar size={17} className="text-[#E50920]" /> Next Eligible Donation
            </h3>
            <div className="text-center py-5 text-xl font-bold text-[#191919]">
              {profile.nextEligibleDate ? formatDisplayDate(profile.nextEligibleDate) : 'Eligible Now'}
            </div>
          </div>
        </div>
      </div>

      <Modal open={editOpen} title="Edit Donor Profile" onClose={() => setEditOpen(false)}>
        <form onSubmit={handleSave} className="space-y-3 text-sm">
          {error && <div className="p-2.5 rounded-xl bg-[#FFF0F2] text-xs text-[#B80016]">{error}</div>}
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <EditInput label="Full Name" value={form.fullName} onChange={(v) => setForm({ ...form, fullName: v })} />
            <EditInput label="Date of Birth" type="date" value={form.dob} onChange={(v) => setForm({ ...form, dob: v })} />
            <div>
              <label className="block text-xs font-bold mb-1">Gender</label>
              <select value={form.gender} onChange={(e) => setForm({ ...form, gender: e.target.value })} className="w-full h-9 px-3 rounded-xl border border-[#EAEAEE] bg-white">
                <option value="Female">Female</option>
                <option value="Male">Male</option>
                <option value="Other">Other</option>
              </select>
            </div>
            <EditInput label="Mobile" value={form.mobile} onChange={(v) => setForm({ ...form, mobile: v })} />
            <EditInput label="Address" value={form.address} onChange={(v) => setForm({ ...form, address: v })} />
            <EditInput label="City" value={form.city} onChange={(v) => setForm({ ...form, city: v })} />
            <EditInput label="State" value={form.state} onChange={(v) => setForm({ ...form, state: v })} />
            <EditInput label="PIN Code" value={form.pinCode} onChange={(v) => setForm({ ...form, pinCode: v })} />
            <div>
              <label className="block text-xs font-bold mb-1">Blood Group</label>
              <select value={form.bloodGroup} onChange={(e) => setForm({ ...form, bloodGroup: e.target.value as BloodGroup })} className="w-full h-9 px-3 rounded-xl border border-[#EAEAEE] bg-white">
                {BLOOD_GROUPS.map((bg) => <option key={bg} value={bg}>{bg}</option>)}
              </select>
            </div>
            <div>
              <label className="block text-xs font-bold mb-1">Availability</label>
              <select value={form.availabilityStatus} onChange={(e) => setForm({ ...form, availabilityStatus: e.target.value })} className="w-full h-9 px-3 rounded-xl border border-[#EAEAEE] bg-white">
                <option value="Available to Donate">Available to Donate</option>
                <option value="Unavailable">Unavailable</option>
              </select>
            </div>
            <EditInput label="Last Donation Date" type="date" value={form.lastDonationDate} onChange={(v) => setForm({ ...form, lastDonationDate: v })} />
          </div>
          <div className="flex justify-end gap-2 pt-3 border-t border-[#F1D4D8]">
            <button type="button" onClick={() => setEditOpen(false)} className="px-4 h-9 rounded-xl border border-[#EAEAEE] font-bold cursor-pointer">Cancel</button>
            <button type="submit" className="px-5 h-9 rounded-xl bg-[#E50920] text-white font-bold cursor-pointer">Save Changes</button>
          </div>
        </form>
      </Modal>
    </div>
  );
};

const DonorRequestsView: React.FC<{ user: User }> = ({ user }) => {
  const [requests, setRequests] = useState<BloodRequest[]>([]);
  const [latestUrgent, setLatestUrgent] = useState<BloodRequest | null>(null);
  const [limit, setLimit] = useState(6);
  const [newOpen, setNewOpen] = useState(false);
  const [selected, setSelected] = useState<BloodRequest | null>(null);
  const [toast, setToast] = useState('');
  const [error, setError] = useState('');

  const load = async (lim = limit) => {
    setError('');
    try {
      const data = await apiRequest<{ requests: BloodRequest[]; latestUrgent: BloodRequest | null }>(
        `/api/requests?limit=${lim}`
      );
      setRequests(data.requests);
      setLatestUrgent(data.latestUrgent);
    } catch (err) {
      setError((err as Error).message);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleRespond = async (req: BloodRequest, action: 'In Progress' | 'Completed') => {
    setError('');
    try {
      await apiRequest(`/api/requests/${req.requestId}/respond`, {
        method: 'POST',
        body: JSON.stringify({ action }),
      });
      setToast(
        action === 'Completed'
          ? 'Request marked Completed and donation recorded!'
          : 'Request marked as In Progress. Thank you for pledging!'
      );
      setSelected(null);
      load();
    } catch (err) {
      setError((err as Error).message);
      setSelected(null);
    }
  };

  return (
    <div className="space-y-4">
      <div className="flex justify-end">
        <button
          type="button"
          onClick={() => setNewOpen(true)}
          className="px-4 h-9 rounded-xl bg-[#E50920] hover:bg-[#CC081C] text-white text-xs font-bold flex items-center gap-1.5 cursor-pointer"
        >
          <Plus size={15} /> New Request
        </button>
      </div>

      <ErrorBanner message={error} onRetry={() => load()} onDismiss={() => setError('')} />

      {toast && (
        <div className="p-3 rounded-xl bg-[#EEFBF3] border border-[#BFE7CD] text-xs font-semibold text-[#159447] flex justify-between gap-2">
          <span>{toast}</span>
          <button type="button" onClick={() => setToast('')} className="underline cursor-pointer shrink-0">Dismiss</button>
        </div>
      )}

      {/* Urgent Hero */}
      <div className="rounded-2xl bg-gradient-to-r from-[#FFF3F5] to-[#FFE5E9] border border-[#F1D4D8] p-6 flex flex-col sm:flex-row items-center justify-between gap-4">
        <div className="space-y-2 flex-1">
          <div className="flex items-center gap-2 text-[#B80016] font-bold text-base">
            <AlertTriangle size={18} className="text-[#E50920]" />
            Urgent Blood Request — Help Save a Life!
          </div>
          {latestUrgent ? (
            <div className="text-sm text-[#191919] space-y-1">
              <div><strong>Patient Name :</strong> {latestUrgent.patientName}</div>
              <div><strong>Blood Group :</strong> {latestUrgent.bloodGroup}</div>
              <div><strong>Hospital :</strong> {latestUrgent.hospitalName}, {latestUrgent.city}</div>
              <div><strong>Units Required :</strong> {latestUrgent.unitsRequired} Unit(s)</div>
              <button
                type="button"
                onClick={() => setSelected(latestUrgent)}
                className="mt-3 px-5 h-9 rounded-xl bg-[#E50920] hover:bg-[#CC081C] text-white text-xs font-bold cursor-pointer"
              >
                Respond / Fulfill Request
              </button>
            </div>
          ) : (
            <p className="text-sm text-[#66666E]">No active urgent blood request at the moment.</p>
          )}
        </div>
        <img
          src="/assets/illustrations/blood_bag_heart_raw.jpg"
          alt="Blood Bag"
          className="w-36 h-36 object-contain mix-blend-multiply shrink-0"
        />
      </div>

      <div className="flex items-center justify-between pt-1">
        <h3 className="text-base font-bold text-[#191919]">Recent Requests</h3>
        <button
          type="button"
          onClick={() => {
            const next = limit === 6 ? 30 : 6;
            setLimit(next);
            load(next);
          }}
          className="text-xs font-bold text-[#E50920] hover:underline cursor-pointer"
        >
          {limit === 6 ? 'View All →' : 'Show Less'}
        </button>
      </div>

      {requests.length === 0 ? (
        <EmptyState
          icon={<Droplet size={22} />}
          title="No blood requests yet"
          description="Submit a new blood request when someone needs a transfusion, or check back as seekers post requests."
          actionLabel="Create Request"
          onAction={() => setNewOpen(true)}
        />
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3.5">
          {requests.map((r) => (
            <button
              key={r.requestId}
              type="button"
              onClick={() => setSelected(r)}
              className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-4 flex items-center justify-between gap-2 hover:border-[#E50920] transition-colors text-left cursor-pointer"
            >
              <div className="min-w-0">
                <div className="text-sm font-bold text-[#191919] truncate">{r.patientName}</div>
                <div className="text-xs text-[#66666E] mt-0.5">
                  {r.bloodGroup} • {r.unitsRequired} Unit{r.unitsRequired > 1 ? 's' : ''}
                </div>
              </div>
              <StatusBadge status={r.status} />
            </button>
          ))}
        </div>
      )}

      <NewRequestModal open={newOpen} defaultCity={user.city} onClose={() => setNewOpen(false)} onCreated={() => load()} />

      <Modal open={Boolean(selected)} title="Blood Request Details" onClose={() => setSelected(null)} maxWidthClass="max-w-md">
        {selected && (
          <div className="space-y-3 text-sm">
            <div className="rounded-xl bg-[#FFF5F6] border border-[#F1D4D8] p-4 space-y-2">
              <InfoRow k="Request Code" v={selected.requestCode} />
              <InfoRow k="Patient" v={selected.patientName} />
              <InfoRow k="Blood Group" v={selected.bloodGroup} />
              <InfoRow k="Hospital" v={`${selected.hospitalName}, ${selected.city}`} />
              <InfoRow k="Units" v={String(selected.unitsRequired)} />
              <InfoRow k="Status" v={selected.status} />
            </div>
            {selected.status === 'Completed' || selected.status === 'Cancelled' ? (
              <div className="p-3 rounded-xl bg-[#F7F5F6] text-xs font-medium text-[#6B6B76] text-center">
                This request is already {selected.status.toLowerCase()} and can no longer be updated.
              </div>
            ) : (
              <div className="flex flex-col sm:flex-row gap-2.5">
                <button
                  type="button"
                  disabled={selected.status === 'In Progress'}
                  onClick={() => handleRespond(selected, 'In Progress')}
                  className="flex-1 h-10 rounded-xl bg-[#1E78D6] hover:bg-[#1864b5] disabled:opacity-50 text-white text-xs font-bold cursor-pointer"
                >
                  Mark In Progress (Pledge)
                </button>
                <button
                  type="button"
                  onClick={() => handleRespond(selected, 'Completed')}
                  className="flex-1 h-10 rounded-xl bg-[#159447] hover:bg-[#117a3a] text-white text-xs font-bold cursor-pointer"
                >
                  Mark Completed (Log Donation)
                </button>
              </div>
            )}
          </div>
        )}
      </Modal>
    </div>
  );
};

const EditInput: React.FC<{ label: string; value: string; type?: string; onChange: (v: string) => void }> = ({
  label,
  value,
  type = 'text',
  onChange,
}) => (
  <div>
    <label className="block text-xs font-bold mb-1">{label}</label>
    <input
      type={type}
      value={value}
      onChange={(e) => onChange(e.target.value)}
      className="w-full h-9 px-3 rounded-xl border border-[#EAEAEE]"
    />
  </div>
);
