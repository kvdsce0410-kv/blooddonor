import React, { useEffect, useState } from 'react';
import {
  BarChart3,
  Bell,
  Calendar,
  Download,
  Droplet,
  Edit3,
  Eye,
  Heart,
  Home,
  Info,
  Megaphone,
  Plus,
  Search,
  Settings,
  Tent,
  ToggleLeft,
  Trash2,
  User as UserIcon,
  Users,
} from 'lucide-react';
import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { BLOOD_GROUPS } from '../types';
import type {
  AdminProfile,
  BloodGroup,
  BloodStock,
  CampStatus,
  DonationCamp,
  DonorProfile,
  NotificationItem,
  PagedResult,
  ReportData,
  SeekerProfile,
  User,
} from '../types';
import { apiRequest, downloadCsvReport } from '../lib/api';
import { formatDisplayDate, formatNumericDate, formatTimestamp, readImageFileAsDataUrl, todayPlusDays } from '../lib/format';
import { InfoRow, SettingsPanel } from './SharedPanels';
import { AvatarCircle, EmptyState, ErrorBanner, LogoutModal, Modal, Sidebar, StatCard, StatusBadge, TopHeaderBar } from './ui';
import type { NavItemDef } from './ui';

interface AdminSummary {
  totalDonors: number;
  totalSeekers: number;
  bloodRequests: number;
  totalStockUnits: number;
  nextCamp: DonationCamp | null;
}

export const AdminDashboard: React.FC<{
  user: User;
  onUserUpdated: (user: User) => void;
  onLoggedOut: () => void;
}> = ({ user, onUserUpdated, onLoggedOut }) => {
  const [activeKey, setActiveKey] = useState('Dashboard');
  const [logoutOpen, setLogoutOpen] = useState(false);
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  const navItems: NavItemDef[] = [
    { key: 'Dashboard', label: 'Dashboard', icon: <Home size={17} />, section: 'Overview' },
    { key: 'Manage Donors', label: 'Manage Donors', icon: <Users size={17} />, section: 'Directory' },
    { key: 'Manage Seekers', label: 'Manage Seekers', icon: <Search size={17} />, section: 'Directory' },
    { key: 'Bloodstock', label: 'Bloodstock', icon: <Droplet size={17} />, section: 'Operations' },
    { key: 'Donation Camps', label: 'Donation Camps', icon: <Tent size={17} />, section: 'Operations' },
    { key: 'Notifications', label: 'Notifications', icon: <Bell size={17} />, section: 'Operations' },
    { key: 'Report', label: 'Reports', icon: <BarChart3 size={17} />, section: 'Operations' },
    { key: 'My Profile', label: 'My Profile', icon: <UserIcon size={17} />, section: 'Account' },
    { key: 'Settings', label: 'Settings', icon: <Settings size={17} />, section: 'Account' },
  ];

  const headerMeta: Record<string, { title: string; icon: React.ReactNode }> = {
    Dashboard: { title: 'Dashboard', icon: <Home size={22} /> },
    'My Profile': { title: 'My Profile', icon: <UserIcon size={22} /> },
    'Manage Donors': { title: 'Manage Donors', icon: <Users size={22} /> },
    'Manage Seekers': { title: 'Manage Seekers', icon: <Search size={22} /> },
    Bloodstock: { title: 'Blood Stock', icon: <Droplet size={22} /> },
    'Donation Camps': { title: 'Donation Camps', icon: <Tent size={22} /> },
    Notifications: { title: 'Notifications', icon: <Bell size={22} /> },
    Report: { title: 'Report', icon: <BarChart3 size={22} /> },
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
          icon={headerMeta[activeKey]?.icon ?? <Home size={22} />}
          title={headerMeta[activeKey]?.title ?? activeKey}
          onOpenMenu={() => setMobileMenuOpen(true)}
        />
        <main className="flex-1 px-4 sm:px-6 pb-8 pt-4 lg:pt-1 overflow-y-auto">
          {activeKey === 'Dashboard' && <AdminHome user={user} onNavigate={setActiveKey} />}
          {activeKey === 'My Profile' && <AdminProfileView onUserUpdated={onUserUpdated} />}
          {activeKey === 'Manage Donors' && <ManageDonorsView />}
          {activeKey === 'Manage Seekers' && <ManageSeekersView />}
          {activeKey === 'Bloodstock' && <BloodStockView />}
          {activeKey === 'Donation Camps' && <DonationCampsView />}
          {activeKey === 'Notifications' && <NotificationsView />}
          {activeKey === 'Report' && <ReportsView />}
          {activeKey === 'Settings' && (
            <SettingsPanel
              adminMode={true}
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
        onConfirm={() => {
          setLogoutOpen(false);
          onLoggedOut();
        }}
      />
    </div>
  );
};

const AdminHome: React.FC<{ user: User; onNavigate: (key: string) => void }> = ({ user, onNavigate }) => {
  const [data, setData] = useState<AdminSummary | null>(null);
  const [error, setError] = useState('');

  const load = async () => {
    setError('');
    try {
      const res = await apiRequest<AdminSummary>('/api/dashboard');
      setData(res);
    } catch (err) {
      setError((err as Error).message);
    }
  };

  useEffect(() => {
    load();
  }, []);

  return (
    <div className="space-y-5">
      {error && <ErrorBanner message={error} onRetry={load} onDismiss={() => setError('')} />}
      <div className="flex items-center justify-between gap-4">
        <div>
          <h2 className="text-[26px] font-bold text-[#191919]">Welcome back, {user.fullName}!</h2>
          <p className="text-sm text-[#66666E] mt-1 flex items-center gap-1.5">
            Here&apos;s what&apos;s happening today <Heart size={14} fill="#E50920" stroke="#E50920" />
          </p>
        </div>
        <img src="/assets/illustrations/blood_drop_raw.jpg" alt="" className="w-16 h-18 object-contain mix-blend-multiply hidden sm:block" />
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <StatCard icon={<Users size={24} />} label="Total Donors" value={data?.totalDonors ?? 0} />
        <StatCard icon={<UserIcon size={24} />} label="Total Seekers" value={data?.totalSeekers ?? 0} />
        <StatCard icon={<Droplet size={24} />} label="Blood Requests" value={data?.bloodRequests ?? 0} />
      </div>

      <div className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-6">
        <h3 className="text-base font-bold text-[#191919]">Available Blood Units</h3>
        <div className="flex items-center justify-center gap-8 py-5">
          <img src="/assets/illustrations/blood_bag_heart_raw.jpg" alt="Blood Bag" className="w-32 h-32 object-contain mix-blend-multiply" />
          <div className="text-center">
            <div className="text-4xl font-extrabold text-[#191919]">{(data?.totalStockUnits ?? 0).toLocaleString()}</div>
            <div className="text-xl font-bold text-[#66666E]">Units</div>
          </div>
        </div>
      </div>

      <div className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-5 space-y-2">
        <div className="flex items-center justify-between">
          <h3 className="text-base font-bold text-[#191919]">Upcoming Camps</h3>
          <button type="button" onClick={() => onNavigate('Donation Camps')} className="text-xs font-bold text-[#E50920] hover:underline cursor-pointer">
            View All →
          </button>
        </div>
        <div className="flex items-center gap-2 text-sm text-[#191919]">
          <Tent size={16} className="text-[#E50920] shrink-0" />
          {data?.nextCamp
            ? `${formatDisplayDate(data.nextCamp.campDate)} • ${data.nextCamp.campName} (${data.nextCamp.location}, ${data.nextCamp.city})`
            : 'No upcoming camps scheduled yet. Open Donation Camps to create one.'}
        </div>
      </div>
    </div>
  );
};

const AdminProfileView: React.FC<{ onUserUpdated: (user: User) => void }> = ({ onUserUpdated }) => {
  const [profile, setProfile] = useState<AdminProfile | null>(null);
  const [editOpen, setEditOpen] = useState(false);
  const [form, setForm] = useState<any>({});
  const [loadError, setLoadError] = useState('');
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  const load = async () => {
    setLoadError('');
    try {
      const data = await apiRequest<{ profile: AdminProfile }>('/api/profile');
      setProfile(data.profile);
      if (data.profile) {
        onUserUpdated(data.profile.user);
        setForm({
          fullName: data.profile.user.fullName,
          mobile: data.profile.user.mobile,
          gender: data.profile.user.gender,
          city: data.profile.user.city,
          department: data.profile.department,
          designation: data.profile.designation,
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
      await apiRequest('/api/profile', { method: 'PUT', body: JSON.stringify(form) });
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
    <div className="max-w-xl mx-auto flex flex-col items-center gap-4">
      {error && !editOpen && <div className="w-full"><ErrorBanner message={error} onDismiss={() => setError('')} /></div>}
      <AvatarCircle user={profile.user} size={114} editable onSelectImage={handlePhoto} />
      <h2 className="text-xl font-bold text-[#191919]">{profile.user.fullName}</h2>
      <StatusBadge status="Administrator" />

      <div className="w-full bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-5 space-y-2.5 text-sm">
        <InfoRow k="Name" v={profile.user.fullName} />
        <InfoRow k="Email" v={profile.user.email} />
        <InfoRow k="Phone" v={profile.user.mobile} />
      </div>

      <div className="w-full bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-5 space-y-2.5 text-sm">
        <h3 className="text-base font-bold text-[#191919] flex items-center gap-2 mb-1">
          <Calendar size={16} className="text-[#E50920]" /> Account Details
        </h3>
        <InfoRow k="Department" v={profile.department} />
        <InfoRow k="Designation" v={profile.designation} />
        <InfoRow k="Date of Join" v={formatNumericDate(profile.joinedDate)} />
        <div className="flex items-center justify-between pt-1">
          <span className="text-[#66666E] font-medium">Status :</span>
          <StatusBadge status={profile.user.status} />
        </div>
      </div>

      <button
        type="button"
        onClick={() => { setError(''); setEditOpen(true); }}
        className="w-full h-11 rounded-xl bg-[#E50920] hover:bg-[#CC081C] text-white text-sm font-bold flex items-center justify-center gap-2 cursor-pointer"
      >
        <Edit3 size={15} /> Edit Profile
      </button>

      <Modal open={editOpen} title="Edit Admin Profile" onClose={() => setEditOpen(false)} maxWidthClass="max-w-md">
        <form onSubmit={handleSave} className="space-y-3 text-sm">
          {error && <div className="p-2.5 rounded-xl bg-[#FFF0F2] text-xs text-[#B80016] font-medium">{error}</div>}
          <AInput label="Full Name" value={form.fullName} onChange={(v) => setForm({ ...form, fullName: v })} required />
          <AInput label="Mobile" value={form.mobile} onChange={(v) => setForm({ ...form, mobile: v })} />
          <div>
            <label className="block text-xs font-bold mb-1">Gender</label>
            <select
              value={form.gender}
              onChange={(e) => setForm({ ...form, gender: e.target.value })}
              className="w-full h-9 px-3 rounded-xl border border-[#EAEAEE] bg-white"
            >
              <option value="Female">Female</option>
              <option value="Male">Male</option>
              <option value="Other">Other</option>
            </select>
          </div>
          <AInput label="City" value={form.city} onChange={(v) => setForm({ ...form, city: v })} />
          <AInput label="Department" value={form.department} onChange={(v) => setForm({ ...form, department: v })} />
          <AInput label="Designation" value={form.designation} onChange={(v) => setForm({ ...form, designation: v })} />
          <div className="flex justify-end gap-2 pt-2 border-t border-[#F1D4D8]">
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

const ManageDonorsView: React.FC = () => {
  const [query, setQuery] = useState('');
  const [page, setPage] = useState(1);
  const [result, setResult] = useState<PagedResult<DonorProfile> | null>(null);
  const [selectedId, setSelectedId] = useState<number | null>(null);
  const [detailItem, setDetailItem] = useState<DonorProfile | null>(null);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  const load = async (q = query, p = page) => {
    setLoading(true);
    setError('');
    try {
      const data = await apiRequest<PagedResult<DonorProfile>>(
        `/api/admin/donors?q=${encodeURIComponent(q)}&page=${p}&pageSize=8`
      );
      setResult(data);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, [page]);

  const selected = result?.items.find((x) => x.userId === selectedId) ?? null;

  const toggleStatus = async () => {
    if (!selected) return;
    setError('');
    setBusy(true);
    try {
      const next = selected.user.status === 'Active' ? 'Inactive' : 'Active';
      await apiRequest(`/api/admin/users/${selected.userId}/status`, {
        method: 'PATCH',
        body: JSON.stringify({ status: next }),
      });
      load();
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setBusy(false);
    }
  };

  const deleteDonor = async () => {
    if (!selected) return;
    setError('');
    setBusy(true);
    try {
      await apiRequest(`/api/admin/users/${selected.userId}`, { method: 'DELETE' });
      setSelectedId(null);
      load();
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setBusy(false);
    }
  };

  const items = result?.items ?? [];

  return (
    <div className="space-y-4">
      <form
        onSubmit={(e) => {
          e.preventDefault();
          setPage(1);
          load(query, 1);
        }}
        className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-2.5 flex gap-2"
      >
        <input
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          placeholder="Search donors..."
          className="flex-1 h-10 px-3 rounded-xl border border-[#EAEAEE] text-sm focus:border-[#E50920] focus:outline-none"
        />
        <button type="submit" className="w-12 h-10 rounded-xl bg-[#E50920] hover:bg-[#CC081C] text-white flex items-center justify-center cursor-pointer" aria-label="Search donors">
          <Search size={17} />
        </button>
      </form>

      {error && <ErrorBanner message={error} onRetry={() => load()} onDismiss={() => setError('')} />}

      {loading ? (
        <div className="bg-white rounded-2xl border border-[#F1D4D8] p-8 text-center text-sm text-[#66666E]">
          Loading donors...
        </div>
      ) : items.length === 0 ? (
        <EmptyState
          icon={<Users size={24} />}
          title={query ? 'No matching donors found' : 'No donors registered yet'}
          description={query ? 'Try a different name, city, or blood group search term.' : 'Registered blood donors will appear here once accounts are created.'}
          actionLabel={query ? 'Clear Search' : undefined}
          onAction={query ? () => { setQuery(''); setPage(1); load('', 1); } : undefined}
        />
      ) : (
        <div className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm border-collapse">
              <thead>
                <tr className="bg-[#FFF5F6] text-[#B80016] border-b border-[#F1D4D8] text-xs font-bold">
                  <th className="py-3 px-4 whitespace-nowrap">Donor ID</th>
                  <th className="py-3 px-4 whitespace-nowrap">Donor Name</th>
                  <th className="py-3 px-4 whitespace-nowrap">Blood Group</th>
                  <th className="py-3 px-4 whitespace-nowrap">Mobile Number</th>
                  <th className="py-3 px-4 whitespace-nowrap">City</th>
                  <th className="py-3 px-4 whitespace-nowrap">Status</th>
                </tr>
              </thead>
              <tbody>
                {items.map((dp) => (
                  <tr
                    key={dp.donorId}
                    onClick={() => setSelectedId(dp.userId)}
                    className={`border-b border-[#EAEAEE] cursor-pointer ${
                      selectedId === dp.userId ? 'bg-[#FFE3E7]/60' : 'hover:bg-[#FFF5F6]/60'
                    }`}
                  >
                    <td className="py-3 px-4 font-bold whitespace-nowrap">{dp.donorCode}</td>
                    <td className="py-3 px-4 whitespace-nowrap">{dp.user.fullName}</td>
                    <td className="py-3 px-4 font-bold text-[#E50920] whitespace-nowrap">{dp.bloodGroup}</td>
                    <td className="py-3 px-4 whitespace-nowrap">{dp.user.mobile}</td>
                    <td className="py-3 px-4 whitespace-nowrap">{dp.user.city}</td>
                    <td className="py-3 px-4 whitespace-nowrap"><StatusBadge status={dp.user.status} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="p-4 flex flex-wrap items-center justify-between gap-3">
            <div className="flex flex-wrap gap-2">
              <button
                type="button"
                disabled={!selected}
                onClick={() => selected && setDetailItem(selected)}
                className="px-3.5 h-9 rounded-xl bg-[#1E78D6] disabled:opacity-50 text-white text-xs font-bold flex items-center gap-1.5 cursor-pointer"
              >
                <Eye size={14} /> View Details
              </button>
              <button
                type="button"
                disabled={!selected || busy}
                onClick={toggleStatus}
                className="px-3.5 h-9 rounded-xl bg-[#159447] disabled:opacity-50 text-white text-xs font-bold flex items-center gap-1.5 cursor-pointer"
              >
                <ToggleLeft size={14} /> Activate / Deactivate
              </button>
              <button
                type="button"
                disabled={!selected || busy}
                onClick={deleteDonor}
                className="px-3.5 h-9 rounded-xl bg-[#E50920] disabled:opacity-50 text-white text-xs font-bold flex items-center gap-1.5 cursor-pointer"
              >
                <Trash2 size={14} /> Delete Donor
              </button>
            </div>
            <Pagination page={result?.page ?? 1} totalPages={result?.totalPages ?? 1} onPage={setPage} />
          </div>
        </div>
      )}

      <Modal open={Boolean(detailItem)} title="Donor Details" onClose={() => setDetailItem(null)} maxWidthClass="max-w-md">
        {detailItem && (
          <div className="space-y-2 text-sm">
            <InfoRow k="Donor ID" v={detailItem.donorCode} />
            <InfoRow k="Name" v={detailItem.user.fullName} />
            <InfoRow k="Blood Group" v={detailItem.bloodGroup} />
            <InfoRow k="Availability" v={detailItem.availabilityStatus} />
            <InfoRow k="Total Donations" v={String(detailItem.totalDonations)} />
            <InfoRow k="Last Donation" v={formatDisplayDate(detailItem.lastDonationDate)} />
            <InfoRow k="Email" v={detailItem.user.email} />
            <InfoRow k="Mobile" v={detailItem.user.mobile} />
            <InfoRow k="Address" v={`${detailItem.user.address}, ${detailItem.user.city}, ${detailItem.user.state} - ${detailItem.user.pinCode}`} />
            <InfoRow k="Status" v={detailItem.user.status} />
          </div>
        )}
      </Modal>
    </div>
  );
};

const ManageSeekersView: React.FC = () => {
  const [query, setQuery] = useState('');
  const [page, setPage] = useState(1);
  const [result, setResult] = useState<PagedResult<SeekerProfile> | null>(null);
  const [selectedId, setSelectedId] = useState<number | null>(null);
  const [detailItem, setDetailItem] = useState<SeekerProfile | null>(null);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  const load = async (q = query, p = page) => {
    setLoading(true);
    setError('');
    try {
      const data = await apiRequest<PagedResult<SeekerProfile>>(
        `/api/admin/seekers?q=${encodeURIComponent(q)}&page=${p}&pageSize=8`
      );
      setResult(data);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, [page]);

  const selected = result?.items.find((x) => x.userId === selectedId) ?? null;

  const toggleStatus = async () => {
    if (!selected) return;
    setError('');
    setBusy(true);
    try {
      const next = selected.user.status === 'Active' ? 'Inactive' : 'Active';
      await apiRequest(`/api/admin/users/${selected.userId}/status`, {
        method: 'PATCH',
        body: JSON.stringify({ status: next }),
      });
      load();
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setBusy(false);
    }
  };

  const deleteSeeker = async () => {
    if (!selected) return;
    setError('');
    setBusy(true);
    try {
      await apiRequest(`/api/admin/users/${selected.userId}`, { method: 'DELETE' });
      setSelectedId(null);
      load();
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setBusy(false);
    }
  };

  const items = result?.items ?? [];

  return (
    <div className="space-y-4">
      <form
        onSubmit={(e) => {
          e.preventDefault();
          setPage(1);
          load(query, 1);
        }}
        className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-2.5 flex gap-2"
      >
        <input
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          placeholder="Search seekers..."
          className="flex-1 h-10 px-3 rounded-xl border border-[#EAEAEE] text-sm focus:border-[#E50920] focus:outline-none"
        />
        <button type="submit" className="w-12 h-10 rounded-xl bg-[#E50920] hover:bg-[#CC081C] text-white flex items-center justify-center cursor-pointer" aria-label="Search seekers">
          <Search size={17} />
        </button>
      </form>

      {error && <ErrorBanner message={error} onRetry={() => load()} onDismiss={() => setError('')} />}

      {loading ? (
        <div className="bg-white rounded-2xl border border-[#F1D4D8] p-8 text-center text-sm text-[#66666E]">
          Loading seekers...
        </div>
      ) : items.length === 0 ? (
        <EmptyState
          icon={<Search size={24} />}
          title={query ? 'No matching seekers found' : 'No blood seekers registered yet'}
          description={query ? 'Try a different name, city, or blood group search term.' : 'Registered blood seekers will appear here once accounts are created.'}
          actionLabel={query ? 'Clear Search' : undefined}
          onAction={query ? () => { setQuery(''); setPage(1); load('', 1); } : undefined}
        />
      ) : (
        <div className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm border-collapse">
              <thead>
                <tr className="bg-[#FFF5F6] text-[#B80016] border-b border-[#F1D4D8] text-xs font-bold">
                  <th className="py-3 px-4 whitespace-nowrap">Seeker ID</th>
                  <th className="py-3 px-4 whitespace-nowrap">Seeker Name</th>
                  <th className="py-3 px-4 whitespace-nowrap">Blood Group</th>
                  <th className="py-3 px-4 whitespace-nowrap">Mobile Number</th>
                  <th className="py-3 px-4 whitespace-nowrap">City</th>
                  <th className="py-3 px-4 whitespace-nowrap">Status</th>
                </tr>
              </thead>
              <tbody>
                {items.map((sp) => (
                  <tr
                    key={sp.seekerId}
                    onClick={() => setSelectedId(sp.userId)}
                    className={`border-b border-[#EAEAEE] cursor-pointer ${
                      selectedId === sp.userId ? 'bg-[#FFE3E7]/60' : 'hover:bg-[#FFF5F6]/60'
                    }`}
                  >
                    <td className="py-3 px-4 font-bold whitespace-nowrap">{sp.seekerCode}</td>
                    <td className="py-3 px-4 whitespace-nowrap">{sp.user.fullName}</td>
                    <td className="py-3 px-4 font-bold text-[#E50920] whitespace-nowrap">{sp.bloodGroupRequired}</td>
                    <td className="py-3 px-4 whitespace-nowrap">{sp.user.mobile}</td>
                    <td className="py-3 px-4 whitespace-nowrap">{sp.user.city}</td>
                    <td className="py-3 px-4 whitespace-nowrap"><StatusBadge status={sp.user.status} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="p-4 flex flex-wrap items-center justify-between gap-3">
            <div className="flex flex-wrap gap-2">
              <button
                type="button"
                disabled={!selected}
                onClick={() => selected && setDetailItem(selected)}
                className="px-3.5 h-9 rounded-xl bg-[#1E78D6] disabled:opacity-50 text-white text-xs font-bold flex items-center gap-1.5 cursor-pointer"
              >
                <Eye size={14} /> View Details
              </button>
              <button
                type="button"
                disabled={!selected || busy}
                onClick={toggleStatus}
                className="px-3.5 h-9 rounded-xl bg-[#159447] disabled:opacity-50 text-white text-xs font-bold flex items-center gap-1.5 cursor-pointer"
              >
                <ToggleLeft size={14} /> Activate / Deactivate
              </button>
              <button
                type="button"
                disabled={!selected || busy}
                onClick={deleteSeeker}
                className="px-3.5 h-9 rounded-xl bg-[#E50920] disabled:opacity-50 text-white text-xs font-bold flex items-center gap-1.5 cursor-pointer"
              >
                <Trash2 size={14} /> Delete Seeker
              </button>
            </div>
            <Pagination page={result?.page ?? 1} totalPages={result?.totalPages ?? 1} onPage={setPage} />
          </div>
        </div>
      )}

      <Modal open={Boolean(detailItem)} title="Seeker Details" onClose={() => setDetailItem(null)} maxWidthClass="max-w-md">
        {detailItem && (
          <div className="space-y-2 text-sm">
            <InfoRow k="Seeker ID" v={detailItem.seekerCode} />
            <InfoRow k="Name" v={detailItem.user.fullName} />
            <InfoRow k="Blood Group Needed" v={detailItem.bloodGroupRequired} />
            <InfoRow k="Patient Name" v={detailItem.patientName} />
            <InfoRow k="Hospital" v={detailItem.hospitalName} />
            <InfoRow k="Units Required" v={String(detailItem.unitsRequired)} />
            <InfoRow k="Required Date" v={formatDisplayDate(detailItem.requiredDate)} />
            <InfoRow k="Email" v={detailItem.user.email} />
            <InfoRow k="Mobile" v={detailItem.user.mobile} />
            <InfoRow k="Status" v={detailItem.user.status} />
          </div>
        )}
      </Modal>
    </div>
  );
};

const BloodStockView: React.FC = () => {
  const [stock, setStock] = useState<BloodStock[]>([]);
  const [totalUnits, setTotalUnits] = useState(0);
  const [bloodGroup, setBloodGroup] = useState<BloodGroup>('A+');
  const [units, setUnits] = useState(1);
  const [saving, setSaving] = useState(false);
  const [loadError, setLoadError] = useState('');
  const [error, setError] = useState('');

  const load = async () => {
    setLoadError('');
    try {
      const data = await apiRequest<{ stock: BloodStock[]; totalUnits: number }>('/api/admin/bloodstock');
      setStock(data.stock);
      setTotalUnits(data.totalUnits);
    } catch (err) {
      setLoadError((err as Error).message);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const adjust = async (mode: 'ADD' | 'UPDATE' | 'REMOVE') => {
    setError('');
    setSaving(true);
    try {
      const data = await apiRequest<{ stock: BloodStock[]; totalUnits: number }>('/api/admin/bloodstock/adjust', {
        method: 'POST',
        body: JSON.stringify({ bloodGroup, mode, units }),
      });
      setStock(data.stock);
      setTotalUnits(data.totalUnits);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="space-y-4">
      {loadError && <ErrorBanner message={loadError} onRetry={load} onDismiss={() => setLoadError('')} />}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-5">
        <div className="lg:col-span-5 space-y-4">
          <div className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-6 flex flex-col items-center">
            <img src="/assets/illustrations/blood_bag_heart_raw.jpg" alt="Blood Bag" className="w-32 h-32 object-contain mix-blend-multiply" />
            <div className="text-xs font-bold text-[#66666E] mt-2">Total Units</div>
            <div className="text-4xl font-extrabold text-[#191919] tabular-nums">{totalUnits.toLocaleString()}</div>
          </div>

          <div className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-5 space-y-3">
            <h3 className="text-base font-bold text-[#191919]">Manage Blood Units</h3>
            {error && <div className="p-2.5 rounded-xl bg-[#FFF0F2] text-xs font-semibold text-[#B80016]">{error}</div>}
            <div>
              <label className="block text-xs font-bold text-[#66666E] mb-1">Blood Group</label>
              <select value={bloodGroup} onChange={(e) => setBloodGroup(e.target.value as BloodGroup)} className="w-full h-10 px-3 rounded-xl border border-[#EAEAEE] bg-white text-sm">
                {BLOOD_GROUPS.map((bg) => <option key={bg} value={bg}>{bg}</option>)}
              </select>
            </div>
            <div>
              <label className="block text-xs font-bold text-[#66666E] mb-1">Units</label>
              <input type="number" min={0} max={10000} value={units} onChange={(e) => setUnits(Number(e.target.value))} className="w-full h-10 px-3 rounded-xl border border-[#EAEAEE] text-sm" />
            </div>
            <button type="button" disabled={saving} onClick={() => adjust('ADD')} className="w-full h-10 rounded-xl bg-[#159447] hover:bg-[#117a3a] disabled:opacity-60 text-white text-sm font-bold cursor-pointer">
              Add Blood Units
            </button>
            <button type="button" disabled={saving} onClick={() => adjust('UPDATE')} className="w-full h-10 rounded-xl bg-[#1E78D6] hover:bg-[#1864b5] disabled:opacity-60 text-white text-sm font-bold cursor-pointer">
              Update Blood Units (Set Exact)
            </button>
            <button type="button" disabled={saving} onClick={() => adjust('REMOVE')} className="w-full h-10 rounded-xl bg-[#E50920] hover:bg-[#CC081C] disabled:opacity-60 text-white text-sm font-bold cursor-pointer">
              Remove Blood Units
            </button>
          </div>
        </div>

        <div className="lg:col-span-7 bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-5">
          <h3 className="text-base font-bold text-[#191919] mb-4">Blood Group Availability</h3>
          <div className="space-y-2.5">
            {stock.map((s) => (
              <div key={s.bloodGroup} className="rounded-xl bg-[#FFF5F6] border border-[#F1D4D8] px-5 py-3.5 flex items-center justify-between">
                <span className="text-base font-bold text-[#B80016]">{s.bloodGroup}</span>
                <span className={`text-base font-bold tabular-nums ${s.unitsAvailable > 0 ? 'text-[#191919]' : 'text-[#E50920]'}`}>
                  {s.unitsAvailable} Units
                </span>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
};

const DonationCampsView: React.FC = () => {
  const [camps, setCamps] = useState<DonationCamp[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [formOpen, setFormOpen] = useState(false);
  const [formError, setFormError] = useState('');
  const [saving, setSaving] = useState(false);
  const [editing, setEditing] = useState<DonationCamp | null>(null);
  const [form, setForm] = useState<any>({
    campName: '',
    campDate: todayPlusDays(7),
    campTime: '9 AM - 2 PM',
    location: '',
    city: '',
    status: 'Registration Open' as CampStatus,
    description: '',
    imagePath: '/assets/illustrations/camp_photo.jpg',
  });
  const [partCamp, setPartCamp] = useState<DonationCamp | null>(null);
  const [participants, setParticipants] = useState<any[]>([]);
  const [enrollEmail, setEnrollEmail] = useState('');
  const [enrollMsg, setEnrollMsg] = useState('');
  const [enrollError, setEnrollError] = useState('');
  const [enrolling, setEnrolling] = useState(false);

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const data = await apiRequest<{ camps: DonationCamp[] }>('/api/camps?all=true');
      setCamps(data.camps);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const openCreate = () => {
    setEditing(null);
    setFormError('');
    setForm({
      campName: '',
      campDate: todayPlusDays(7),
      campTime: '9 AM - 2 PM',
      location: '',
      city: '',
      status: 'Registration Open',
      description: '',
      imagePath: '/assets/illustrations/camp_photo.jpg',
    });
    setFormOpen(true);
  };

  const openEdit = (c: DonationCamp) => {
    setEditing(c);
    setFormError('');
    setForm({
      campName: c.campName,
      campDate: c.campDate,
      campTime: c.campTime,
      location: c.location,
      city: c.city,
      status: c.status,
      description: c.description,
      imagePath: c.imagePath || '/assets/illustrations/camp_photo.jpg',
    });
    setFormOpen(true);
  };

  const handleSaveCamp = async (e: React.FormEvent) => {
    e.preventDefault();
    setFormError('');
    setSaving(true);
    try {
      if (editing) {
        await apiRequest(`/api/admin/camps/${editing.campId}`, { method: 'PUT', body: JSON.stringify(form) });
      } else {
        await apiRequest('/api/admin/camps', { method: 'POST', body: JSON.stringify(form) });
      }
      setFormOpen(false);
      load();
    } catch (err) {
      setFormError((err as Error).message);
    } finally {
      setSaving(false);
    }
  };

  const openParticipants = async (c: DonationCamp) => {
    setPartCamp(c);
    setEnrollMsg('');
    setEnrollError('');
    setParticipants([]);
    try {
      const data = await apiRequest<{ participants: any[] }>(`/api/admin/camps/${c.campId}/participants`);
      setParticipants(data.participants);
    } catch (err) {
      setEnrollError((err as Error).message);
    }
  };

  const handleEnroll = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!partCamp) return;
    setEnrollMsg('');
    setEnrollError('');
    setEnrolling(true);
    try {
      const res = await apiRequest<{ message: string }>(`/api/admin/camps/${partCamp.campId}/enroll`, {
        method: 'POST',
        body: JSON.stringify({ email: enrollEmail }),
      });
      setEnrollMsg(res.message);
      setEnrollEmail('');
      const data = await apiRequest<{ participants: any[] }>(`/api/admin/camps/${partCamp.campId}/participants`);
      setParticipants(data.participants);
      load();
    } catch (err) {
      setEnrollError((err as Error).message);
    } finally {
      setEnrolling(false);
    }
  };

  const handleDelete = async (campId: number) => {
    setError('');
    try {
      await apiRequest(`/api/admin/camps/${campId}`, { method: 'DELETE' });
      load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  return (
    <div className="space-y-4">
      <div className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-6 flex flex-col sm:flex-row items-center gap-6">
        <img src="/assets/illustrations/camp_tent_raw.jpg" alt="Camp Tent" className="w-32 h-28 object-contain mix-blend-multiply shrink-0" />
        <div className="space-y-2 text-center sm:text-left">
          <h2 className="text-xl font-bold text-[#191919]">Manage Donation Camps</h2>
          <p className="text-sm text-[#66666E]">Create, edit, or delete upcoming blood donation camps and track participant registrations.</p>
          <button
            type="button"
            onClick={openCreate}
            className="mt-1 px-5 h-10 rounded-xl bg-[#E50920] hover:bg-[#CC081C] text-white text-sm font-bold inline-flex items-center gap-1.5 cursor-pointer"
          >
            <Plus size={16} /> Create Camp
          </button>
        </div>
      </div>

      {error && <ErrorBanner message={error} onRetry={load} onDismiss={() => setError('')} />}

      {loading ? (
        <div className="bg-white rounded-2xl border border-[#F1D4D8] p-8 text-center text-sm text-[#66666E]">
          Loading donation camps...
        </div>
      ) : camps.length === 0 ? (
        <EmptyState
          icon={<Tent size={24} />}
          title="No donation camps scheduled"
          description="Create your first blood donation camp to announce it to donors and seekers."
          actionLabel="Create Camp"
          onAction={openCreate}
        />
      ) : (
        <div className="space-y-3.5">
          {camps.map((c) => (
            <div key={c.campId} className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-4 flex flex-col md:flex-row gap-4 items-start">
              <img src={c.imagePath || '/assets/illustrations/camp_photo.jpg'} alt={c.campName} className="w-full md:w-48 h-36 object-cover rounded-xl shrink-0" />
              <div className="flex-1 space-y-1.5">
                <div className="flex flex-wrap items-center gap-2">
                  <h3 className="text-base font-bold text-[#191919]">{c.campName}</h3>
                  <StatusBadge status={c.status} />
                </div>
                <div className="text-sm text-[#66666E]">
                  {formatDisplayDate(c.campDate)} • {c.campTime} • {c.location}, {c.city}
                </div>
                <div className="text-xs font-bold text-[#159447]">Registered Participants: {c.registeredCount}</div>
                <div className="flex flex-wrap gap-2 pt-2">
                  <button type="button" onClick={() => openParticipants(c)} className="px-3.5 h-8 rounded-lg bg-[#159447] text-white text-xs font-bold cursor-pointer">
                    Register Participants
                  </button>
                  <button type="button" onClick={() => openEdit(c)} className="px-3.5 h-8 rounded-lg bg-[#1E78D6] text-white text-xs font-bold inline-flex items-center gap-1 cursor-pointer">
                    <Edit3 size={12} /> Edit Camp
                  </button>
                  <button type="button" onClick={() => handleDelete(c.campId)} className="px-3.5 h-8 rounded-lg bg-[#E50920] text-white text-xs font-bold inline-flex items-center gap-1 cursor-pointer">
                    <Trash2 size={12} /> Delete Camp
                  </button>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}

      <Modal open={formOpen} title={editing ? 'Edit Donation Camp' : 'Create Donation Camp'} onClose={() => setFormOpen(false)}>
        <form onSubmit={handleSaveCamp} className="space-y-3 text-sm">
          {formError && <div className="p-2.5 rounded-xl bg-[#FFF0F2] text-xs font-medium text-[#B80016]">{formError}</div>}
          <AInput label="Camp Name *" value={form.campName} onChange={(v) => setForm({ ...form, campName: v })} required />
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <AInput label="Date *" type="date" value={form.campDate} onChange={(v) => setForm({ ...form, campDate: v })} required />
            <AInput label="Time *" value={form.campTime} onChange={(v) => setForm({ ...form, campTime: v })} required />
          </div>
          <AInput label="Location *" value={form.location} onChange={(v) => setForm({ ...form, location: v })} required />
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <AInput label="City *" value={form.city} onChange={(v) => setForm({ ...form, city: v })} required />
            <div>
              <label className="block text-xs font-bold mb-1">Status *</label>
              <select value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value })} className="w-full h-9 px-3 rounded-xl border border-[#EAEAEE] bg-white">
                <option value="Registration Open">Registration Open</option>
                <option value="Closed">Closed</option>
                <option value="Completed">Completed</option>
              </select>
            </div>
          </div>
          <div>
            <label className="block text-xs font-bold mb-1">Description</label>
            <textarea
              value={form.description}
              onChange={(e) => setForm({ ...form, description: e.target.value })}
              rows={3}
              className="w-full p-2.5 rounded-xl border border-[#EAEAEE]"
            />
          </div>
          <div className="flex justify-end gap-2 pt-2">
            <button type="button" disabled={saving} onClick={() => setFormOpen(false)} className="px-4 h-9 rounded-xl border border-[#EAEAEE] disabled:opacity-60 font-bold cursor-pointer">Cancel</button>
            <button type="submit" disabled={saving} className="px-5 h-9 rounded-xl bg-[#E50920] hover:bg-[#CC081C] disabled:opacity-60 text-white font-bold cursor-pointer">
              {saving ? 'Saving...' : editing ? 'Update Camp' : 'Create Camp'}
            </button>
          </div>
        </form>
      </Modal>

      <Modal open={Boolean(partCamp)} title={`Participants — ${partCamp?.campName ?? ''}`} onClose={() => setPartCamp(null)} maxWidthClass="max-w-md">
        <div className="space-y-3 text-sm">
          {enrollError && <div className="p-2.5 rounded-xl bg-[#FFF0F2] text-xs font-semibold text-[#B80016]">{enrollError}</div>}
          {enrollMsg && <div className="p-2.5 rounded-xl bg-[#EEFBF3] text-xs font-semibold text-[#159447]">{enrollMsg}</div>}
          <div className="max-h-48 overflow-y-auto divide-y divide-[#EAEAEE] border border-[#EAEAEE] rounded-xl">
            {participants.length === 0 ? (
              <div className="p-4 text-center text-xs text-[#66666E]">No participants registered yet.</div>
            ) : (
              participants.map((p) => (
                <div key={p.userId} className="p-3 flex justify-between items-center text-xs">
                  <div>
                    <div className="font-bold text-[#191919]">{p.fullName}</div>
                    <div className="text-[#66666E]">{p.email}</div>
                  </div>
                  <StatusBadge status={p.role === 'DONOR' ? 'Available to Donate' : p.role} />
                </div>
              ))
            )}
          </div>
          <form onSubmit={handleEnroll} className="flex flex-col sm:flex-row gap-2">
            <input
              type="email"
              value={enrollEmail}
              onChange={(e) => setEnrollEmail(e.target.value)}
              placeholder="Registered user's email"
              className="flex-1 h-9 px-3 rounded-xl border border-[#EAEAEE] text-xs"
              required
            />
            <button type="submit" disabled={enrolling} className="px-4 h-9 rounded-xl bg-[#E50920] hover:bg-[#CC081C] disabled:opacity-60 text-white text-xs font-bold cursor-pointer">
              {enrolling ? 'Enrolling...' : 'Enroll User'}
            </button>
          </form>
        </div>
      </Modal>
    </div>
  );
};

const NotificationsView: React.FC = () => {
  const [items, setItems] = useState<NotificationItem[]>([]);
  const [unreadCount, setUnreadCount] = useState(0);
  const [limit, setLimit] = useState(8);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [broadcastOpen, setBroadcastOpen] = useState(false);
  const [broadcastError, setBroadcastError] = useState('');
  const [sending, setSending] = useState(false);
  const [title, setTitle] = useState('');
  const [message, setMessage] = useState('');
  const [category, setCategory] = useState('System Update');

  const load = async (lim = limit) => {
    setLoading(true);
    setError('');
    try {
      const data = await apiRequest<{ notifications: NotificationItem[]; unreadCount: number }>(
        `/api/admin/notifications?limit=${lim}`
      );
      setItems(data.notifications);
      setUnreadCount(data.unreadCount);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const markAllRead = async () => {
    setError('');
    try {
      await apiRequest('/api/admin/notifications/mark-read', { method: 'POST' });
      load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  const sendBroadcast = async (e: React.FormEvent) => {
    e.preventDefault();
    setBroadcastError('');
    setSending(true);
    try {
      await apiRequest('/api/admin/notifications/broadcast', {
        method: 'POST',
        body: JSON.stringify({ title, message, category }),
      });
      setTitle('');
      setMessage('');
      setBroadcastOpen(false);
      load();
    } catch (err) {
      setBroadcastError((err as Error).message);
    } finally {
      setSending(false);
    }
  };

  return (
    <div className="space-y-4">
      <div className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-6 flex flex-col sm:flex-row items-center gap-5">
        <div className="relative w-20 h-20 rounded-2xl bg-[#FFF0F2] flex items-center justify-center text-[#E50920] shrink-0">
          <Bell size={40} />
          {unreadCount > 0 && (
            <span className="absolute -top-2 -right-2 w-7 h-7 rounded-full bg-[#E50920] text-white text-xs font-bold flex items-center justify-center border-2 border-white">
              {unreadCount > 9 ? '9+' : unreadCount}
            </span>
          )}
        </div>
        <div className="flex-1 text-center sm:text-left space-y-1.5">
          <h2 className="text-xl font-bold text-[#191919]">System &amp; Emergency Notifications</h2>
          <p className="text-sm text-[#66666E]">Real-time alerts for urgent blood requests, camp schedules, and platform updates.</p>
          <div className="flex flex-wrap justify-center sm:justify-start gap-2 pt-1">
            <button
              type="button"
              disabled={unreadCount === 0}
              onClick={markAllRead}
              className="px-4 h-8 rounded-xl bg-[#FFE3E7] text-[#B80016] border border-[#F1D4D8] disabled:opacity-50 text-xs font-bold cursor-pointer"
            >
              Mark All Read
            </button>
            <button
              type="button"
              onClick={() => { setBroadcastError(''); setBroadcastOpen(true); }}
              className="px-4 h-8 rounded-xl bg-[#E50920] hover:bg-[#CC081C] text-white text-xs font-bold cursor-pointer"
            >
              Send Broadcast
            </button>
          </div>
        </div>
      </div>

      {error && <ErrorBanner message={error} onRetry={() => load()} onDismiss={() => setError('')} />}

      {loading ? (
        <div className="bg-white rounded-2xl border border-[#F1D4D8] p-8 text-center text-sm text-[#66666E]">
          Loading notifications...
        </div>
      ) : items.length === 0 ? (
        <EmptyState
          icon={<Bell size={24} />}
          title="No notifications yet"
          description="System alerts, urgent blood requests, and broadcasts will appear here."
          actionLabel="Send Broadcast"
          onAction={() => { setBroadcastError(''); setBroadcastOpen(true); }}
        />
      ) : (
        <>
          <div className="space-y-2.5">
            {items.map((n) => (
              <div key={n.notificationId} className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-4 flex items-center gap-4">
                <div className="w-10 h-10 rounded-xl bg-[#FFF0F2] flex items-center justify-center text-[#E50920] shrink-0">
                  {n.category === 'Urgent Blood Request' ? (
                    <Droplet size={20} />
                  ) : n.category === 'Donation Camp Alert' ? (
                    <Megaphone size={20} />
                  ) : (
                    <Info size={20} />
                  )}
                </div>
                <div className="flex-1 min-w-0">
                  <div className="text-sm font-bold text-[#191919]">
                    {n.title} {!n.isRead && <span className="text-[#E50920] text-xs ml-1">[New]</span>}
                  </div>
                  <div className="text-xs text-[#66666E] mt-0.5">{n.message}</div>
                </div>
                <div className="text-xs text-[#66666E] whitespace-nowrap hidden sm:block">
                  {formatTimestamp(n.createdAt)}
                </div>
              </div>
            ))}
          </div>

          <button
            type="button"
            onClick={() => {
              const next = limit === 8 ? 100 : 8;
              setLimit(next);
              load(next);
            }}
            className="w-full h-10 rounded-xl bg-[#E50920] hover:bg-[#CC081C] text-white text-sm font-bold cursor-pointer"
          >
            {limit === 8 ? 'View All Notifications →' : 'Show Recent Only'}
          </button>
        </>
      )}

      <Modal open={broadcastOpen} title="Send Broadcast Notification" onClose={() => setBroadcastOpen(false)} maxWidthClass="max-w-md">
        <form onSubmit={sendBroadcast} className="space-y-3 text-sm">
          {broadcastError && <div className="p-2.5 rounded-xl bg-[#FFF0F2] text-xs font-medium text-[#B80016]">{broadcastError}</div>}
          <AInput label="Title *" value={title} onChange={setTitle} required />
          <div>
            <label className="block text-xs font-bold mb-1">Category</label>
            <select value={category} onChange={(e) => setCategory(e.target.value)} className="w-full h-9 px-3 rounded-xl border border-[#EAEAEE] bg-white">
              <option value="System Update">System Update</option>
              <option value="Urgent Blood Request">Urgent Blood Request</option>
              <option value="Donation Camp Alert">Donation Camp Alert</option>
            </select>
          </div>
          <div>
            <label className="block text-xs font-bold mb-1">Message *</label>
            <textarea value={message} onChange={(e) => setMessage(e.target.value)} rows={3} className="w-full p-2.5 rounded-xl border border-[#EAEAEE]" required />
          </div>
          <div className="flex justify-end gap-2 pt-2">
            <button type="button" disabled={sending} onClick={() => setBroadcastOpen(false)} className="px-4 h-9 rounded-xl border border-[#EAEAEE] disabled:opacity-60 font-bold cursor-pointer">Cancel</button>
            <button type="submit" disabled={sending} className="px-5 h-9 rounded-xl bg-[#E50920] hover:bg-[#CC081C] disabled:opacity-60 text-white font-bold cursor-pointer">
              {sending ? 'Sending...' : 'Broadcast Now'}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
};

const ReportsView: React.FC = () => {
  const reportTypes = [
    'Donor Report',
    'Seeker Report',
    'Blood Request Report',
    'Bloodstock Report',
    'Donation Camp Report',
  ];
  const [selectedType, setSelectedType] = useState(reportTypes[0]);
  const [report, setReport] = useState<ReportData | null>(null);
  const [loading, setLoading] = useState(true);
  const [downloading, setDownloading] = useState(false);
  const [error, setError] = useState('');

  const load = async (type = selectedType) => {
    setLoading(true);
    setError('');
    try {
      const d = await apiRequest<{ report: ReportData }>(`/api/admin/reports?type=${encodeURIComponent(type)}`);
      setReport(d.report);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load(selectedType);
  }, [selectedType]);

  const handleDownload = async () => {
    setError('');
    setDownloading(true);
    try {
      await downloadCsvReport(selectedType);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setDownloading(false);
    }
  };

  return (
    <div className="space-y-4">
      <div className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-4 flex flex-wrap items-center justify-between gap-3">
        <div className="flex flex-wrap items-center gap-3">
          <span className="text-sm font-bold text-[#191919]">Select Report:</span>
          <select
            value={selectedType}
            onChange={(e) => setSelectedType(e.target.value)}
            className="h-10 px-3 rounded-xl border border-[#EAEAEE] bg-white text-sm min-w-[200px] sm:min-w-[230px]"
          >
            {reportTypes.map((t) => <option key={t} value={t}>{t}</option>)}
          </select>
        </div>
        <button
          type="button"
          disabled={downloading}
          onClick={handleDownload}
          className="px-5 h-10 rounded-xl bg-[#E50920] hover:bg-[#CC081C] disabled:opacity-60 text-white text-sm font-bold flex items-center gap-2 cursor-pointer"
        >
          <Download size={16} /> {downloading ? 'Downloading...' : 'Download Report'}
        </button>
      </div>

      {error && <ErrorBanner message={error} onRetry={() => load(selectedType)} onDismiss={() => setError('')} />}

      {loading ? (
        <div className="bg-white rounded-2xl border border-[#F1D4D8] p-8 text-center text-sm text-[#66666E]">
          Generating report...
        </div>
      ) : report && (
        <>
          {(report.rows.length > 0 || selectedType === 'Bloodstock Report') && (
            <div className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-5">
              <div className="text-sm font-bold text-[#B80016] mb-3">
                {report.reportTitle} — {report.summaryLine}
              </div>
              <div className="w-full h-64">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={report.chartSeries} margin={{ top: 8, right: 16, left: -12, bottom: 4 }}>
                    <CartesianGrid strokeDasharray="3 3" stroke="#F1D4D8" />
                    <XAxis dataKey="label" tick={{ fill: '#191919', fontSize: 12 }} />
                    <YAxis allowDecimals={false} tick={{ fill: '#66666E', fontSize: 12 }} />
                    <Tooltip />
                    <Bar dataKey="value" fill="#E50920" radius={[8, 8, 0, 0]} />
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </div>
          )}

          {report.rows.length === 0 ? (
            <EmptyState
              icon={<BarChart3 size={24} />}
              title={`No ${selectedType.toLowerCase()} records yet`}
              description="Once records are added for this category, charts and table rows will appear automatically."
            />
          ) : (
            <div className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm overflow-hidden">
              <div className="overflow-x-auto">
                <table className="w-full text-left text-sm border-collapse">
                  <thead>
                    <tr className="bg-[#FFF5F6] text-[#B80016] border-b border-[#F1D4D8] text-xs font-bold">
                      {report.columns.map((c) => (
                        <th key={c} className="py-3 px-4 whitespace-nowrap">{c}</th>
                      ))}
                    </tr>
                  </thead>
                  <tbody>
                    {report.rows.map((row, i) => (
                      <tr key={i} className="border-b border-[#EAEAEE] hover:bg-[#FFF5F6]/50">
                        {row.map((cell, j) => (
                          <td key={j} className="py-2.5 px-4 whitespace-nowrap">{cell}</td>
                        ))}
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}
        </>
      )}
    </div>
  );
};

const Pagination: React.FC<{ page: number; totalPages: number; onPage: (p: number) => void }> = ({
  page,
  totalPages,
  onPage,
}) => (
  <div className="flex items-center gap-1.5">
    <button
      type="button"
      disabled={page <= 1}
      onClick={() => onPage(page - 1)}
      className="w-8 h-8 rounded-lg border border-[#EAEAEE] text-xs font-bold disabled:opacity-40 cursor-pointer"
    >
      &lt;
    </button>
    {Array.from({ length: totalPages }, (_, i) => i + 1).map((p) => (
      <button
        key={p}
        type="button"
        onClick={() => onPage(p)}
        className={`w-8 h-8 rounded-lg text-xs font-bold cursor-pointer ${
          p === page ? 'bg-[#E50920] text-white' : 'border border-[#EAEAEE] text-[#191919] hover:bg-[#FFF5F6]'
        }`}
      >
        {p}
      </button>
    ))}
    <button
      type="button"
      disabled={page >= totalPages}
      onClick={() => onPage(page + 1)}
      className="w-8 h-8 rounded-lg border border-[#EAEAEE] text-xs font-bold disabled:opacity-40 cursor-pointer"
    >
      &gt;
    </button>
  </div>
);

const AInput: React.FC<{
  label: string;
  value: string;
  type?: string;
  required?: boolean;
  onChange: (v: string) => void;
}> = ({ label, value, type = 'text', required = false, onChange }) => (
  <div>
    <label className="block text-xs font-bold mb-1">{label}</label>
    <input
      type={type}
      value={value}
      required={required}
      onChange={(e) => onChange(e.target.value)}
      className="w-full h-9 px-3 rounded-xl border border-[#EAEAEE]"
    />
  </div>
);
