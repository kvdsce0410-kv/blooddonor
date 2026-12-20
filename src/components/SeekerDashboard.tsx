import React, { useEffect, useState } from 'react';
import {
  AlertTriangle,
  Calendar,
  Clock,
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
import type { BloodRequest, SeekerProfile, User } from '../types';
import { apiRequest } from '../lib/api';
import { formatDisplayDate, formatNumericDate, readImageFileAsDataUrl } from '../lib/format';
import { AnnouncementsPanel, FindDonorsPanel, InfoRow, SettingsPanel, UpcomingCampsPanel } from './SharedPanels';
import {
  AvatarCircle,
  EcgWave,
  EmptyState,
  ErrorBanner,
  LogoutModal,
  Modal,
  NewRequestModal,
  Sidebar,
  StatCard,
  StatusBadge,
  TopHeaderBar,
} from './ui';
import type { NavItemDef } from './ui';

interface SeekerSummary {
  availableDonors: number;
  myRequestsCount: number;
  myCompletedCount: number;
  myPendingCount: number;
  latestUrgent: BloodRequest | null;
}

export const SeekerDashboard: React.FC<{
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
    { key: 'Request Blood', label: 'Request Blood', icon: <Droplet size={17} />, section: 'Overview' },
    { key: 'My Blood Requests', label: 'My Blood Requests', icon: <Clock size={17} />, section: 'Overview' },
    { key: 'Announcements', label: 'Announcements', icon: <Megaphone size={17} />, section: 'Community' },
    { key: 'Upcoming Camps', label: 'Upcoming Camps', icon: <Tent size={17} />, section: 'Community' },
    { key: 'My Profile', label: 'My Profile', icon: <UserIcon size={17} />, section: 'Account' },
    { key: 'Settings', label: 'Settings', icon: <Settings size={17} />, section: 'Account' },
  ];

  const headerMeta: Record<string, { title: string; icon: React.ReactNode }> = {
    Dashboard: { title: 'Dashboard', icon: <Home size={22} /> },
    'My Profile': { title: 'My Profile', icon: <UserIcon size={22} /> },
    'Find Blood Donors': { title: 'Find Blood Donors', icon: <Search size={22} /> },
    'Request Blood': { title: 'Request Blood', icon: <Droplet size={22} /> },
    'My Blood Requests': { title: 'My Blood Requests', icon: <Clock size={22} /> },
    Announcements: { title: 'Announcements', icon: <Megaphone size={22} /> },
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
          {activeKey === 'Dashboard' && <SeekerHome user={user} onNavigate={setActiveKey} />}
          {activeKey === 'My Profile' && <SeekerProfileView onUserUpdated={onUserUpdated} />}
          {activeKey === 'Find Blood Donors' && <FindDonorsPanel />}
          {activeKey === 'Request Blood' && (
            <SeekerRequestBloodView user={user} onViewAll={() => setActiveKey('My Blood Requests')} />
          )}
          {activeKey === 'My Blood Requests' && <MyBloodRequestsView user={user} />}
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

const SeekerHome: React.FC<{ user: User; onNavigate: (key: string) => void }> = ({ user, onNavigate }) => {
  const [data, setData] = useState<SeekerSummary | null>(null);
  const [error, setError] = useState('');

  const load = async () => {
    setError('');
    try {
      const res = await apiRequest<SeekerSummary>('/api/dashboard');
      setData(res);
    } catch (err) {
      setError((err as Error).message);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const urgent = data?.latestUrgent;

  return (
    <div className="space-y-5">
      {error && <ErrorBanner message={error} onRetry={load} onDismiss={() => setError('')} />}
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h2 className="text-[26px] font-bold text-[#191919] leading-tight">Welcome back, {user.fullName}!</h2>
          <p className="text-sm text-[#66666E] mt-1 flex items-center gap-1.5">
            Every Drop Counts <Heart size={14} fill="#E50920" stroke="#E50920" />
          </p>
        </div>
        <EcgWave className="hidden xl:block w-44 h-10" />
        <div className="flex items-center gap-3">
          <img src="/assets/illustrations/blood_drop_raw.jpg" alt="" className="w-14 h-16 object-contain mix-blend-multiply" />
          <div className="text-lg font-bold text-[#B80016] leading-tight">
            Find Blood,
            <br />
            Save Lives
          </div>
        </div>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard icon={<UserIcon size={24} />} label="Available Donors" value={data?.availableDonors ?? 0} valueColor="#159447" />
        <StatCard icon={<Droplet size={24} />} label="My Requests" value={data?.myRequestsCount ?? 0} />
        <StatCard icon={<Heart size={24} />} label="Completed" value={data?.myCompletedCount ?? 0} />
        <StatCard icon={<Clock size={24} />} label="Pending" value={data?.myPendingCount ?? 0} />
      </div>

      <h3 className="text-base font-bold text-[#191919] pt-1">Quick Actions</h3>
      <div className="flex flex-col lg:flex-row gap-4 items-center">
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 flex-1 w-full">
          <div className="rounded-2xl bg-[#FFF5F6] border border-[#F1D4D8] p-6 flex flex-col items-center text-center gap-2.5">
            <Search size={34} className="text-[#E50920]" />
            <div className="text-base font-bold text-[#191919]">Find Donors</div>
            <div className="text-xs text-[#66666E]">Search for blood donors near you</div>
            <button
              type="button"
              onClick={() => onNavigate('Find Blood Donors')}
              className="mt-1 px-5 h-9 rounded-xl bg-[#E50920] hover:bg-[#CC081C] text-white text-xs font-bold cursor-pointer"
            >
              Search Now →
            </button>
          </div>

          <div className="rounded-2xl bg-[#FFF5F6] border border-[#F1D4D8] p-6 flex flex-col items-center text-center gap-2.5">
            <Droplet size={34} className="text-[#E50920]" />
            <div className="text-base font-bold text-[#191919]">Request Blood</div>
            <div className="text-xs text-[#66666E]">Need blood? Raise a request</div>
            <button
              type="button"
              onClick={() => onNavigate('Request Blood')}
              className="mt-1 px-5 h-9 rounded-xl bg-[#E50920] hover:bg-[#CC081C] text-white text-xs font-bold cursor-pointer"
            >
              Request Now →
            </button>
          </div>
        </div>
        <img
          src="/assets/illustrations/blood_bag_heart_raw.jpg"
          alt="Blood Bag"
          className="w-40 h-40 object-contain mix-blend-multiply hidden lg:block shrink-0"
        />
      </div>

      <div className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-5 space-y-2">
        <div className="flex items-center justify-between">
          <span className="flex items-center gap-2 text-sm font-bold text-[#191919]">
            <Megaphone size={17} className="text-[#E50920]" /> Important Updates
          </span>
          <button type="button" onClick={() => onNavigate('Announcements')} className="text-xs font-bold text-[#E50920] hover:underline cursor-pointer">
            View All →
          </button>
        </div>
        <div className="flex flex-wrap items-center justify-between gap-2 text-sm">
          {urgent ? (
            <>
              <span>
                <strong className="text-[#E50920]">Emergency:</strong> Blood Group {urgent.bloodGroup} requested at{' '}
                {urgent.hospitalName}, {urgent.city}
              </span>
              <span className="text-xs text-[#66666E]">{formatDisplayDate(urgent.createdAt)}</span>
            </>
          ) : (
            <span className="text-[#66666E]">All systems active. Search available donors or submit a blood request anytime.</span>
          )}
        </div>
      </div>
    </div>
  );
};

const SeekerProfileView: React.FC<{ onUserUpdated: (user: User) => void }> = ({ onUserUpdated }) => {
  const [profile, setProfile] = useState<SeekerProfile | null>(null);
  const [editOpen, setEditOpen] = useState(false);
  const [form, setForm] = useState<any>({});
  const [loadError, setLoadError] = useState('');
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  const load = async () => {
    setLoadError('');
    try {
      const data = await apiRequest<{ profile: SeekerProfile }>('/api/profile');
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
          hospitalName: data.profile.hospitalName,
        });
      }
    } catch (err) {
      setLoadError((err as Error).message);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handlePhoto = async (file: File) => {
    setError('');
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
    setSaving(true);
    try {
      await apiRequest('/api/profile', {
        method: 'PUT',
        body: JSON.stringify(form),
      });
      setEditOpen(false);
      load();
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setSaving(false);
    }
  };

  if (loadError) {
    return <ErrorBanner message={loadError} onRetry={load} />;
  }

  if (!profile) {
    return <div className="bg-white rounded-2xl border border-[#F1D4D8] p-8 text-center text-sm text-[#66666E]">Loading profile...</div>;
  }

  return (
    <div className="space-y-4">
      {error && !editOpen && <ErrorBanner message={error} onDismiss={() => setError('')} />}
      <div className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-6 flex flex-wrap items-center gap-6">
        <AvatarCircle user={profile.user} size={106} editable onSelectImage={handlePhoto} />
        <div className="flex-1 min-w-[200px] space-y-1.5">
          <h2 className="text-xl font-bold text-[#191919]">{profile.user.fullName}</h2>
          <StatusBadge status="Blood Seeker" />
          <div className="text-sm text-[#66666E] pt-1">User ID : {profile.seekerCode}</div>
          <div className="text-sm text-[#66666E]">Email : {profile.user.email}</div>
        </div>
        <div className="flex flex-col items-end gap-2">
          <img src="/assets/illustrations/blood_drop_raw.jpg" alt="" className="w-14 h-16 object-contain mix-blend-multiply hidden sm:block" />
          <button
            type="button"
            onClick={() => { setError(''); setEditOpen(true); }}
            className="px-4 h-9 rounded-xl bg-[#E50920] hover:bg-[#CC081C] text-white text-xs font-bold flex items-center gap-1.5 cursor-pointer"
          >
            <Edit3 size={14} /> Edit Profile
          </button>
        </div>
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
            <h3 className="text-base font-bold text-[#191919] flex items-center gap-2 mb-3">
              <Droplet size={17} className="text-[#E50920]" /> Request Summary
            </h3>
            <div className="flex items-center justify-around py-4">
              <div className="text-center">
                <div className="text-3xl font-bold text-[#191919]">{profile.totalRequests}</div>
                <div className="text-xs text-[#66666E] mt-1">Total Requests</div>
              </div>
              <img src="/assets/illustrations/blood_drop_raw.jpg" alt="" className="w-14 h-16 object-contain mix-blend-multiply" />
            </div>
          </div>
          <div className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-5">
            <h3 className="text-base font-bold text-[#191919] flex items-center gap-2 mb-3">
              <Calendar size={17} className="text-[#E50920]" /> Last Request
            </h3>
            <div className="text-center py-5 text-xl font-bold text-[#191919]">
              {profile.lastRequestDate ? formatDisplayDate(profile.lastRequestDate) : 'No Requests Yet'}
            </div>
          </div>
        </div>
      </div>

      <Modal open={editOpen} title="Edit Seeker Profile" onClose={() => setEditOpen(false)}>
        <form onSubmit={handleSave} className="space-y-3 text-sm">
          {error && <div className="p-2.5 rounded-xl bg-[#FFF0F2] text-xs text-[#B80016]">{error}</div>}
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <FInput label="Full Name" value={form.fullName} onChange={(v) => setForm({ ...form, fullName: v })} />
            <FInput label="Date of Birth" type="date" value={form.dob} onChange={(v) => setForm({ ...form, dob: v })} />
            <div>
              <label className="block text-xs font-bold mb-1">Gender</label>
              <select value={form.gender} onChange={(e) => setForm({ ...form, gender: e.target.value })} className="w-full h-9 px-3 rounded-xl border border-[#EAEAEE] bg-white">
                <option value="Female">Female</option>
                <option value="Male">Male</option>
                <option value="Other">Other</option>
              </select>
            </div>
            <FInput label="Mobile" value={form.mobile} onChange={(v) => setForm({ ...form, mobile: v })} />
            <FInput label="Address" value={form.address} onChange={(v) => setForm({ ...form, address: v })} />
            <FInput label="City" value={form.city} onChange={(v) => setForm({ ...form, city: v })} />
            <FInput label="State" value={form.state} onChange={(v) => setForm({ ...form, state: v })} />
            <FInput label="PIN Code" value={form.pinCode} onChange={(v) => setForm({ ...form, pinCode: v })} />
            <FInput label="Hospital Name" value={form.hospitalName} onChange={(v) => setForm({ ...form, hospitalName: v })} />
          </div>
          <div className="flex justify-end gap-2 pt-3 border-t border-[#F1D4D8]">
            <button type="button" disabled={saving} onClick={() => setEditOpen(false)} className="px-4 h-9 rounded-xl border border-[#EAEAEE] disabled:opacity-60 font-bold cursor-pointer">Cancel</button>
            <button type="submit" disabled={saving} className="px-5 h-9 rounded-xl bg-[#E50920] hover:bg-[#CC081C] disabled:opacity-60 text-white font-bold cursor-pointer">
              {saving ? 'Saving...' : 'Save Changes'}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
};

const SeekerRequestBloodView: React.FC<{ user: User; onViewAll: () => void }> = ({ user, onViewAll }) => {
  const [requests, setRequests] = useState<BloodRequest[]>([]);
  const [urgent, setUrgent] = useState<BloodRequest | null>(null);
  const [newOpen, setNewOpen] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const data = await apiRequest<{ requests: BloodRequest[]; latestUrgent: BloodRequest | null }>(
        '/api/requests?limit=6'
      );
      setRequests(data.requests);
      setUrgent(data.latestUrgent);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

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

      {error && <ErrorBanner message={error} onRetry={load} onDismiss={() => setError('')} />}

      <div className="rounded-2xl bg-gradient-to-r from-[#FFF3F5] to-[#FFE5E9] border border-[#F1D4D8] p-6 flex flex-col sm:flex-row items-center justify-between gap-4">
        <div className="space-y-1.5 flex-1 text-sm">
          <div className="flex items-center gap-2 text-[#B80016] font-bold text-base mb-2">
            <AlertTriangle size={18} className="text-[#E50920]" />
            Urgent Blood Request — Help Save a Life!
          </div>
          <div><strong>Patient Name :</strong> {urgent?.patientName ?? 'No active urgent request'}</div>
          <div><strong>Blood Group :</strong> {urgent?.bloodGroup ?? '-'}</div>
          <div><strong>Hospital :</strong> {urgent ? `${urgent.hospitalName}, ${urgent.city}` : '-'}</div>
          <div><strong>Units Required :</strong> {urgent ? `${urgent.unitsRequired} Unit(s)` : '-'}</div>
        </div>
        <img src="/assets/illustrations/blood_bag_heart_raw.jpg" alt="" className="w-36 h-36 object-contain mix-blend-multiply shrink-0" />
      </div>

      <div className="flex items-center justify-between pt-1">
        <h3 className="text-base font-bold text-[#191919]">Recent Requests</h3>
        <button type="button" onClick={onViewAll} className="text-xs font-bold text-[#E50920] hover:underline cursor-pointer">
          View All →
        </button>
      </div>

      {loading ? (
        <div className="bg-white rounded-2xl border border-[#F1D4D8] p-8 text-center text-sm text-[#66666E]">
          Loading recent blood requests...
        </div>
      ) : requests.length === 0 ? (
        <EmptyState
          icon={<Droplet size={24} />}
          title="No blood requests yet"
          description="Need blood for a patient? Create your first request and donors nearby will be notified."
          actionLabel="Create Request"
          onAction={() => setNewOpen(true)}
        />
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3.5">
          {requests.map((r) => (
            <div key={r.requestId} className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-4 flex items-center justify-between gap-2">
              <div className="min-w-0">
                <div className="text-sm font-bold text-[#191919] truncate">{r.patientName}</div>
                <div className="text-xs text-[#66666E] mt-0.5">{r.bloodGroup} • {r.unitsRequired} Unit{r.unitsRequired > 1 ? 's' : ''}</div>
              </div>
              <StatusBadge status={r.status} />
            </div>
          ))}
        </div>
      )}

      <NewRequestModal open={newOpen} defaultCity={user.city} onClose={() => setNewOpen(false)} onCreated={load} />
    </div>
  );
};

const MyBloodRequestsView: React.FC<{ user: User }> = ({ user }) => {
  const [requests, setRequests] = useState<BloodRequest[]>([]);
  const [selectedId, setSelectedId] = useState<number | null>(null);
  const [viewItem, setViewItem] = useState<BloodRequest | null>(null);
  const [newOpen, setNewOpen] = useState(false);
  const [loading, setLoading] = useState(true);
  const [cancelling, setCancelling] = useState(false);
  const [error, setError] = useState('');
  const [msg, setMsg] = useState('');

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const data = await apiRequest<{ requests: BloodRequest[] }>('/api/requests?mine=true');
      setRequests(data.requests);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const selected = requests.find((r) => r.requestId === selectedId) ?? null;

  const handleCancel = async () => {
    if (!selected) return;
    setError('');
    setMsg('');
    setCancelling(true);
    try {
      await apiRequest(`/api/requests/${selected.requestId}/cancel`, { method: 'POST' });
      setMsg(`Request ${selected.requestCode} cancelled.`);
      load();
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setCancelling(false);
    }
  };

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between gap-2">
        <h2 className="text-base font-bold text-[#191919]">My Blood Requests</h2>
        <button
          type="button"
          onClick={() => setNewOpen(true)}
          className="px-4 h-9 rounded-xl bg-[#E50920] hover:bg-[#CC081C] text-white text-xs font-bold flex items-center gap-1.5 cursor-pointer"
        >
          <Plus size={15} /> New Request
        </button>
      </div>

      {error && <ErrorBanner message={error} onRetry={load} onDismiss={() => setError('')} />}

      {msg && (
        <div className="p-3 rounded-xl bg-[#EEFBF3] border border-[#BFE7CD] text-xs font-semibold text-[#159447] flex justify-between gap-2">
          <span>{msg}</span>
          <button type="button" onClick={() => setMsg('')} className="underline cursor-pointer">Dismiss</button>
        </div>
      )}

      {loading ? (
        <div className="bg-white rounded-2xl border border-[#F1D4D8] p-8 text-center text-sm text-[#66666E]">
          Loading your blood requests...
        </div>
      ) : requests.length === 0 ? (
        <EmptyState
          icon={<Clock size={24} />}
          title="No blood requests created yet"
          description="Requests you submit will appear here so you can track donor responses and status updates."
          actionLabel="Create Request"
          onAction={() => setNewOpen(true)}
        />
      ) : (
        <div className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm border-collapse">
              <thead>
                <tr className="bg-[#FFF5F6] text-[#B80016] border-b border-[#F1D4D8] text-xs font-bold">
                  <th className="py-3 px-4 whitespace-nowrap">Request ID</th>
                  <th className="py-3 px-4 whitespace-nowrap">Patient Name</th>
                  <th className="py-3 px-4 whitespace-nowrap">Blood Group</th>
                  <th className="py-3 px-4 whitespace-nowrap">Hospital</th>
                  <th className="py-3 px-4 whitespace-nowrap">Units</th>
                  <th className="py-3 px-4 whitespace-nowrap">Request Date</th>
                  <th className="py-3 px-4 whitespace-nowrap">Status</th>
                </tr>
              </thead>
              <tbody>
                {requests.map((r) => (
                  <tr
                    key={r.requestId}
                    onClick={() => setSelectedId(r.requestId)}
                    className={`border-b border-[#EAEAEE] cursor-pointer transition-colors ${
                      selectedId === r.requestId ? 'bg-[#FFE3E7]/60' : 'hover:bg-[#FFF5F6]/60'
                    }`}
                  >
                    <td className="py-3 px-4 font-bold whitespace-nowrap">{r.requestCode}</td>
                    <td className="py-3 px-4 whitespace-nowrap">{r.patientName}</td>
                    <td className="py-3 px-4 font-bold text-[#E50920] whitespace-nowrap">{r.bloodGroup}</td>
                    <td className="py-3 px-4 whitespace-nowrap">{r.hospitalName}, {r.city}</td>
                    <td className="py-3 px-4 whitespace-nowrap">{r.unitsRequired}</td>
                    <td className="py-3 px-4 whitespace-nowrap">{formatDisplayDate(r.requiredDate)}</td>
                    <td className="py-3 px-4 whitespace-nowrap"><StatusBadge status={r.status} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="p-4 flex flex-wrap justify-end gap-2.5 bg-white">
            <button
              type="button"
              disabled={!selected}
              onClick={() => selected && setViewItem(selected)}
              className="px-4 h-9 rounded-xl bg-[#1E78D6] hover:bg-[#1864b5] disabled:opacity-50 text-white text-xs font-bold cursor-pointer"
            >
              View Details
            </button>
            <button
              type="button"
              disabled={!selected || cancelling || (selected.status !== 'Pending' && selected.status !== 'In Progress')}
              onClick={handleCancel}
              className="px-4 h-9 rounded-xl bg-[#FFE3E7] hover:bg-[#FCDCE1] disabled:opacity-50 text-[#B80016] border border-[#F1D4D8] text-xs font-bold cursor-pointer"
            >
              {cancelling ? 'Cancelling...' : 'Cancel Request'}
            </button>
          </div>
        </div>
      )}

      <NewRequestModal open={newOpen} defaultCity={user.city} onClose={() => setNewOpen(false)} onCreated={load} />

      <Modal open={Boolean(viewItem)} title="Blood Request Details" onClose={() => setViewItem(null)} maxWidthClass="max-w-md">
        {viewItem && (
          <div className="space-y-2 text-sm">
            <InfoRow k="Request ID" v={viewItem.requestCode} />
            <InfoRow k="Patient Name" v={viewItem.patientName} />
            <InfoRow k="Blood Group" v={viewItem.bloodGroup} />
            <InfoRow k="Hospital" v={`${viewItem.hospitalName}, ${viewItem.city}`} />
            <InfoRow k="Units Required" v={String(viewItem.unitsRequired)} />
            <InfoRow k="Required Date" v={formatDisplayDate(viewItem.requiredDate)} />
            <InfoRow k="Urgency" v={viewItem.urgency} />
            <InfoRow k="Status" v={viewItem.status} />
            <InfoRow k="Notes" v={viewItem.notes || '-'} />
          </div>
        )}
      </Modal>
    </div>
  );
};

const FInput: React.FC<{ label: string; value: string; type?: string; onChange: (v: string) => void }> = ({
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
