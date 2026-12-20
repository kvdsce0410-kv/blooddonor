import React, { useEffect, useState } from 'react';
import {
  AlertTriangle,
  Bell,
  Calendar,
  ChevronRight,
  Clock,
  Info,
  Lock,
  LogOut,
  MapPin,
  Megaphone,
  Phone,
  RefreshCw,
  Search,
  Settings,
  Shield,
  Tent,
  Trash2,
} from 'lucide-react';
import { BLOOD_GROUPS } from '../types';
import type { Announcement, DonationCamp, DonorProfile, User } from '../types';
import { apiRequest } from '../lib/api';
import { formatDisplayDate } from '../lib/format';
import { AvatarCircle, EmptyState, ErrorBanner, Modal, StatusBadge } from './ui';
import { PWAInstallButton } from './PWAControls';

export const FindDonorsPanel: React.FC = () => {
  const [bloodGroup, setBloodGroup] = useState('Select Blood Group');
  const [city, setCity] = useState('');
  const [donors, setDonors] = useState<DonorProfile[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [selectedDonor, setSelectedDonor] = useState<DonorProfile | null>(null);
  const [limit, setLimit] = useState(6);

  const load = async (bgVal = bloodGroup, cityVal = city, lim = limit) => {
    setLoading(true);
    setError('');
    try {
      const qs = new URLSearchParams();
      if (bgVal && bgVal !== 'Select Blood Group') qs.set('bloodGroup', bgVal);
      if (cityVal.trim()) qs.set('city', cityVal.trim());
      if (lim > 0) qs.set('limit', String(lim));
      const data = await apiRequest<{ donors: DonorProfile[] }>(`/api/donors/search?${qs.toString()}`);
      setDonors(data.donors);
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
      <form
        onSubmit={(e) => {
          e.preventDefault();
          setLimit(24);
          load(bloodGroup, city, 24);
        }}
        className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-3 flex flex-wrap items-center gap-3"
      >
        <select
          value={bloodGroup}
          onChange={(e) => setBloodGroup(e.target.value)}
          className="h-10 px-3 rounded-xl border border-[#EAEAEE] bg-white text-sm min-w-[200px] focus:border-[#E50920] focus:outline-none"
        >
          <option value="Select Blood Group">Select Blood Group</option>
          {BLOOD_GROUPS.map((bg) => (
            <option key={bg} value={bg}>{bg}</option>
          ))}
        </select>
        <input
          type="text"
          value={city}
          onChange={(e) => setCity(e.target.value)}
          placeholder="Enter City"
          className="h-10 px-3 rounded-xl border border-[#EAEAEE] text-sm flex-1 min-w-[200px] focus:border-[#E50920] focus:outline-none"
        />
        <button
          type="submit"
          className="h-10 px-6 rounded-xl bg-[#E50920] hover:bg-[#CC081C] text-white text-sm font-bold cursor-pointer"
        >
          Search
        </button>
      </form>

      <div className="flex items-center justify-between">
        <h2 className="text-base font-bold text-[#191919]">Available Donors</h2>
        <button
          type="button"
          onClick={() => {
            setBloodGroup('Select Blood Group');
            setCity('');
            setLimit(0);
            load('Select Blood Group', '', 0);
          }}
          className="text-xs font-bold text-[#E50920] hover:underline cursor-pointer"
        >
          View All →
        </button>
      </div>

      <ErrorBanner message={error} onRetry={() => load()} onDismiss={() => setError('')} />

      {loading ? (
        <div className="bg-white rounded-2xl border border-[#F1D4D8] p-8 text-center text-sm text-[#66666E]">
          Loading available donors...
        </div>
      ) : donors.length === 0 ? (
        <EmptyState
          icon={<Search size={22} />}
          title="No available donors found"
          description="Try broadening your blood group or city filter, or check back once donors register."
          actionLabel="Clear Filters"
          onAction={() => {
            setBloodGroup('Select Blood Group');
            setCity('');
            setLimit(0);
            load('Select Blood Group', '', 0);
          }}
        />
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {donors.map((dp) => (
            <div
              key={dp.donorId}
              className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-5 flex flex-col items-center text-center"
            >
              <AvatarCircle user={dp.user} size={76} />
              <div className="mt-3 text-base font-bold text-[#191919]">{dp.user.fullName}</div>
              <div className="mt-1.5">
                <StatusBadge status={dp.bloodGroup} variant="solidRed" />
              </div>
              <div className="mt-2 flex items-center gap-1 text-xs text-[#66666E]">
                <MapPin size={13} className="text-[#E50920]" />
                {dp.user.city}
              </div>
              <button
                type="button"
                onClick={() => setSelectedDonor(dp)}
                className="mt-3 w-full max-w-[170px] h-9 rounded-xl bg-[#E50920] hover:bg-[#CC081C] text-white text-xs font-bold flex items-center justify-center gap-1.5 cursor-pointer"
              >
                <Phone size={13} /> Contact
              </button>
            </div>
          ))}
        </div>
      )}

      <Modal
        open={Boolean(selectedDonor)}
        title="Donor Contact Details"
        onClose={() => setSelectedDonor(null)}
        maxWidthClass="max-w-sm"
      >
        {selectedDonor && (
          <div className="space-y-3">
            <div className="text-base font-bold text-[#E50920]">
              {selectedDonor.user.fullName} ({selectedDonor.bloodGroup})
            </div>
            <div className="rounded-xl bg-[#FFF5F6] border border-[#F1D4D8] p-4 space-y-2 text-sm">
              <InfoRow k="Donor ID" v={selectedDonor.donorCode} />
              <InfoRow k="Mobile" v={selectedDonor.user.mobile} />
              <InfoRow k="Email" v={selectedDonor.user.email} />
              <InfoRow k="Location" v={`${selectedDonor.user.city}, ${selectedDonor.user.state}`} />
              <InfoRow k="Status" v={selectedDonor.availabilityStatus} />
            </div>
            <button
              type="button"
              onClick={() => setSelectedDonor(null)}
              className="w-full h-10 rounded-xl bg-[#E50920] text-white text-sm font-bold cursor-pointer"
            >
              Close
            </button>
          </div>
        )}
      </Modal>
    </div>
  );
};

export const AnnouncementsPanel: React.FC<{ onNavigateToCamps: () => void }> = ({ onNavigateToCamps }) => {
  const [items, setItems] = useState<Announcement[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [selected, setSelected] = useState<Announcement | null>(null);
  const [toast, setToast] = useState('');

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const data = await apiRequest<{ announcements: Announcement[] }>('/api/announcements');
      setItems(data.announcements);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleCampRegister = async (campId: number | null) => {
    if (!campId) {
      onNavigateToCamps();
      return;
    }
    try {
      const res = await apiRequest<{ message: string }>(`/api/camps/${campId}/register`, { method: 'POST' });
      setToast(res.message);
    } catch (err) {
      setToast((err as Error).message);
    }
  };

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <h2 className="text-base font-bold text-[#191919]">Important Announcements</h2>
        <button
          type="button"
          onClick={load}
          className="inline-flex items-center gap-1.5 text-xs font-bold text-[#E50920] hover:underline cursor-pointer"
        >
          <RefreshCw size={13} /> Refresh
        </button>
      </div>

      {toast && (
        <div className="p-3 rounded-xl bg-[#EEFBF3] border border-[#BFE7CD] text-xs font-semibold text-[#159447] flex justify-between">
          <span>{toast}</span>
          <button type="button" onClick={() => setToast('')} className="underline cursor-pointer">Dismiss</button>
        </div>
      )}

      <ErrorBanner message={error} onRetry={load} onDismiss={() => setError('')} />

      {loading ? (
        <div className="bg-white rounded-2xl border border-[#F1D4D8] p-8 text-center text-sm text-[#66666E]">
          Loading announcements...
        </div>
      ) : items.length === 0 ? (
        <EmptyState
          icon={<Megaphone size={22} />}
          title="No announcements yet"
          description="Urgent blood requests and newly scheduled donation camps will appear here automatically."
          actionLabel="View Camps"
          onAction={onNavigateToCamps}
        />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          {items.map((a) => {
          const isEmerg = a.category === 'Emergency';
          const isCamp = a.category === 'Camp';
          const cardBg = isEmerg
            ? 'bg-[#FFF5F6] border-[#F1D4D8]'
            : isCamp
            ? 'bg-[#EEFBF3] border-[#BFE7CD]'
            : 'bg-[#EFF7FF] border-[#C7E1FA]';

          return (
            <div key={a.announcementId} className={`rounded-2xl border p-5 flex flex-col items-center text-center ${cardBg}`}>
              <StatusBadge status={a.category} />
              <div className="my-3">
                {isEmerg ? (
                  <AlertTriangle size={34} className="text-[#E50920]" />
                ) : isCamp ? (
                  <Tent size={34} className="text-[#159447]" />
                ) : (
                  <Info size={34} className="text-[#1E78D6]" />
                )}
              </div>
              <h3 className="text-base font-bold text-[#191919]">{a.title}</h3>
              <div className="text-xs text-[#191919] mt-2 space-y-1 flex-1">
                {a.bloodGroup && <div className="font-bold">Blood Group : {a.bloodGroup}</div>}
                {a.location && <div>Location : {a.location}</div>}
                <div className="whitespace-pre-line">{a.details}</div>
                <div className="text-[#66666E] pt-1">Posted : {formatDisplayDate(a.postedDate)}</div>
              </div>
              <button
                type="button"
                onClick={() => (isCamp ? handleCampRegister(a.campId) : setSelected(a))}
                className={`mt-4 w-full max-w-[180px] h-9 rounded-xl text-white text-xs font-bold cursor-pointer ${
                  isEmerg
                    ? 'bg-[#E50920] hover:bg-[#CC081C]'
                    : isCamp
                    ? 'bg-[#159447] hover:bg-[#117a3a]'
                    : 'bg-[#1E78D6] hover:bg-[#1864b5]'
                }`}
              >
                {isEmerg ? 'View Details' : isCamp ? 'Register Now' : 'Read More'}
              </button>
            </div>
          );
        })}
        </div>
      )}

      <Modal open={Boolean(selected)} title={selected?.title || 'Details'} onClose={() => setSelected(null)} maxWidthClass="max-w-md">
        {selected && (
          <div className="space-y-3 text-sm text-[#191919]">
            <StatusBadge status={selected.category} />
            {selected.bloodGroup && <div><strong>Blood Group:</strong> {selected.bloodGroup}</div>}
            {selected.location && <div><strong>Location:</strong> {selected.location}</div>}
            <p className="whitespace-pre-line leading-relaxed">{selected.details}</p>
            {selected.category === 'Awareness' && (
              <p className="text-xs text-[#66666E]">
                Healthy adults aged 18–65 weighing over 50 kg can donate blood safely every 90 days.
              </p>
            )}
            <button
              type="button"
              onClick={() => setSelected(null)}
              className="w-full h-10 rounded-xl bg-[#E50920] text-white text-sm font-bold cursor-pointer"
            >
              Close
            </button>
          </div>
        )}
      </Modal>
    </div>
  );
};

export const UpcomingCampsPanel: React.FC = () => {
  const [camps, setCamps] = useState<DonationCamp[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [selected, setSelected] = useState<DonationCamp | null>(null);
  const [message, setMessage] = useState('');

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const data = await apiRequest<{ camps: DonationCamp[] }>('/api/camps');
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

  const handleRegister = async (camp: DonationCamp) => {
    setError('');
    try {
      const res = await apiRequest<{ message: string }>(`/api/camps/${camp.campId}/register`, { method: 'POST' });
      setMessage(res.message);
      load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between gap-2">
        <h2 className="text-base font-bold text-[#141416]">Upcoming Donation Camps</h2>
        <button
          type="button"
          onClick={load}
          className="inline-flex items-center gap-1.5 text-xs font-semibold text-[#C8102E] hover:underline cursor-pointer"
        >
          <RefreshCw size={13} /> Refresh
        </button>
      </div>
      <ErrorBanner message={error} onRetry={load} onDismiss={() => setError('')} />
      {message && (
        <div className="p-3 rounded-xl bg-[#EEFBF3] border border-[#BFE7CD] text-xs font-semibold text-[#159447] flex justify-between gap-2">
          <span>{message}</span>
          <button type="button" onClick={() => setMessage('')} className="underline cursor-pointer shrink-0">Dismiss</button>
        </div>
      )}

      {loading ? (
        <div className="bg-white rounded-2xl border border-[#F1D4D8] p-8 text-center text-sm text-[#66666E]">
          Loading upcoming camps...
        </div>
      ) : camps.length === 0 ? (
        <EmptyState
          icon={<Tent size={22} />}
          title="No upcoming camps scheduled"
          description="When an administrator publishes a blood donation camp, it will show up here for registration."
        />
      ) : (
        <div className="space-y-4">
          {camps.map((camp) => (
            <div
              key={camp.campId}
              className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-5 flex flex-col md:flex-row gap-5 items-start"
            >
              <img
                src={camp.imagePath || '/assets/illustrations/camp_photo.jpg'}
                alt={camp.campName}
                className="w-full md:w-64 h-44 object-cover rounded-2xl shrink-0"
              />
              <div className="flex-1 space-y-2">
                <h3 className="text-lg font-bold text-[#191919]">{camp.campName}</h3>
                <div className="flex items-center gap-2 text-sm text-[#191919]">
                  <Calendar size={15} className="text-[#E50920]" /> {formatDisplayDate(camp.campDate)}
                </div>
                <div className="flex items-center gap-2 text-sm text-[#191919]">
                  <Clock size={15} className="text-[#E50920]" /> {camp.campTime}
                </div>
                <div className="flex items-center gap-2 text-sm text-[#191919]">
                  <MapPin size={15} className="text-[#E50920]" /> {camp.location}, {camp.city}
                </div>
                <div className="pt-1">
                  <StatusBadge status={camp.status} />
                </div>
                <div className="flex flex-wrap gap-2.5 pt-2">
                  <button
                    type="button"
                    disabled={Boolean(camp.isRegistered) || camp.status !== 'Registration Open'}
                    onClick={() => handleRegister(camp)}
                    className={`px-5 h-9 rounded-xl text-white text-xs font-bold cursor-pointer disabled:opacity-60 ${
                      camp.isRegistered ? 'bg-[#159447]' : 'bg-[#E50920] hover:bg-[#CC081C]'
                    }`}
                  >
                    {camp.isRegistered ? 'Registered' : 'Register Now →'}
                  </button>
                  <button
                    type="button"
                    onClick={() => setSelected(camp)}
                    className="px-4 h-9 rounded-xl border border-[#EAEAEE] text-xs font-bold text-[#191919] hover:bg-[#F9FAFB] cursor-pointer"
                  >
                    View Camp Details
                  </button>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}

      <Modal open={Boolean(selected)} title="Camp Details" onClose={() => setSelected(null)} maxWidthClass="max-w-md">
        {selected && (
          <div className="space-y-2.5 text-sm">
            <h3 className="text-base font-bold text-[#E50920]">{selected.campName}</h3>
            <InfoRow k="Date" v={formatDisplayDate(selected.campDate)} />
            <InfoRow k="Time" v={selected.campTime} />
            <InfoRow k="Location" v={`${selected.location}, ${selected.city}`} />
            <InfoRow k="Status" v={selected.status} />
            <InfoRow k="Participants" v={String(selected.registeredCount)} />
            {selected.description && <p className="text-xs text-[#66666E] pt-2 leading-relaxed">{selected.description}</p>}
          </div>
        )}
      </Modal>
    </div>
  );
};

export const SettingsPanel: React.FC<{
  adminMode: boolean;
  user: User;
  onUserUpdated: (user: User) => void;
  onLogoutClick: () => void;
  onAccountDeleted: () => void;
}> = ({ adminMode, user, onUserUpdated, onLogoutClick, onAccountDeleted }) => {
  const [modal, setModal] = useState<'password' | 'notif' | 'privacy' | 'account' | 'delete' | null>(null);
  const [curPass, setCurPass] = useState('');
  const [newPass, setNewPass] = useState('');
  const [confPass, setConfPass] = useState('');
  const [notifyEmail, setNotifyEmail] = useState(user.notifyEmail);
  const [notifyUrgent, setNotifyUrgent] = useState(user.notifyUrgent);
  const [privacyPublic, setPrivacyPublic] = useState(user.privacyPublicProfile);
  const [feedback, setFeedback] = useState('');
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    setNotifyEmail(user.notifyEmail);
    setNotifyUrgent(user.notifyUrgent);
    setPrivacyPublic(user.privacyPublicProfile);
  }, [user.notifyEmail, user.notifyUrgent, user.privacyPublicProfile]);

  const handlePasswordChange = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setFeedback('');
    if (newPass.length < 6 || newPass !== confPass) {
      setError('New password must be at least 6 characters and match confirmation.');
      return;
    }
    setSaving(true);
    try {
      const res = await apiRequest<{ message: string }>('/api/account/change-password', {
        method: 'POST',
        body: JSON.stringify({ currentPassword: curPass, newPassword: newPass }),
      });
      setFeedback(res.message);
      setCurPass('');
      setNewPass('');
      setConfPass('');
      setModal(null);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setSaving(false);
    }
  };

  const handlePrefsSave = async () => {
    setError('');
    setSaving(true);
    try {
      const res = await apiRequest<{ user: User }>('/api/account/preferences', {
        method: 'PUT',
        body: JSON.stringify({ notifyEmail, notifyUrgent, privacyPublicProfile: privacyPublic }),
      });
      onUserUpdated(res.user);
      setFeedback('Preferences saved.');
      setModal(null);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setSaving(false);
    }
  };

  const handleDeleteAccount = async () => {
    setError('');
    setSaving(true);
    try {
      await apiRequest('/api/account', { method: 'DELETE' });
      onAccountDeleted();
    } catch (err) {
      setError((err as Error).message);
      setModal(null);
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="max-w-3xl mx-auto space-y-5">
      {adminMode && (
        <div className="flex justify-center">
          <div className="w-24 h-24 rounded-3xl bg-white border border-[#F1D4D8] shadow-sm flex items-center justify-center text-[#E50920]">
            <Settings size={48} />
          </div>
        </div>
      )}

      {feedback && (
        <div className="p-3 rounded-xl bg-[#EEFBF3] border border-[#BFE7CD] text-xs font-semibold text-[#159447]">
          {feedback}
        </div>
      )}

      {error && !modal && <ErrorBanner message={error} onDismiss={() => setError('')} />}

      <div className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm p-5">
        <h2 className="text-base font-bold text-[#141416] mb-2">Account Settings</h2>
        <div className="divide-y divide-[#EAEAEE]">
          <SettingRow icon={<Lock size={18} />} label="Change Password" onClick={() => { setError(''); setModal('password'); }} />
          <SettingRow icon={<Bell size={18} />} label="Notification Preferences" onClick={() => { setError(''); setModal('notif'); }} />
          <SettingRow icon={<Shield size={18} />} label="Privacy Settings" onClick={() => { setError(''); setModal('privacy'); }} />
          {adminMode ? (
            <SettingRow icon={<Settings size={18} />} label="Account Summary" onClick={() => setModal('account')} />
          ) : (
            <SettingRow icon={<Trash2 size={18} />} label="Delete Account" onClick={() => { setError(''); setModal('delete'); }} />
          )}
        </div>
      </div>

      <PWAInstallButton variant="default" className="w-full justify-center" />

      <button
        type="button"
        onClick={onLogoutClick}
        className={`w-full h-11 rounded-xl text-sm font-semibold flex items-center justify-center gap-2 cursor-pointer ${
          adminMode
            ? 'bg-[#C8102E] hover:bg-[#A80D24] text-white'
            : 'bg-[#FFE3E7] hover:bg-[#FCDCE1] text-[#A80D24] border border-[#F1D4D8]'
        }`}
      >
        <LogOut size={16} /> Sign out
      </button>

      <Modal open={modal === 'password'} title="Change Password" onClose={() => setModal(null)} maxWidthClass="max-w-sm">
        <form onSubmit={handlePasswordChange} className="space-y-3">
          {error && <div className="p-2.5 rounded-xl bg-[#FFF0F2] text-xs text-[#B80016] font-medium">{error}</div>}
          <input type="password" placeholder="Current Password" value={curPass} onChange={(e) => setCurPass(e.target.value)} className="w-full h-10 px-3 rounded-xl border border-[#EAEAEE] text-sm" required />
          <input type="password" placeholder="New Password (min 6 chars)" value={newPass} onChange={(e) => setNewPass(e.target.value)} className="w-full h-10 px-3 rounded-xl border border-[#EAEAEE] text-sm" required />
          <input type="password" placeholder="Confirm New Password" value={confPass} onChange={(e) => setConfPass(e.target.value)} className="w-full h-10 px-3 rounded-xl border border-[#EAEAEE] text-sm" required />
          <button type="submit" disabled={saving} className="w-full h-10 rounded-xl bg-[#E50920] hover:bg-[#CC081C] disabled:opacity-60 text-white text-sm font-bold cursor-pointer">
            {saving ? 'Updating...' : 'Update Password'}
          </button>
        </form>
      </Modal>

      <Modal open={modal === 'notif'} title="Notification Preferences" onClose={() => setModal(null)} maxWidthClass="max-w-sm">
        <div className="space-y-3 text-sm">
          {error && <div className="p-2.5 rounded-xl bg-[#FFF0F2] text-xs text-[#B80016] font-medium">{error}</div>}
          <label className="flex items-center gap-2.5 cursor-pointer">
            <input type="checkbox" checked={notifyEmail} onChange={(e) => setNotifyEmail(e.target.checked)} className="accent-[#E50920]" />
            Receive Email Notifications
          </label>
          <label className="flex items-center gap-2.5 cursor-pointer">
            <input type="checkbox" checked={notifyUrgent} onChange={(e) => setNotifyUrgent(e.target.checked)} className="accent-[#E50920]" />
            Receive Urgent Blood Request Alerts
          </label>
          <button type="button" disabled={saving} onClick={handlePrefsSave} className="w-full h-10 mt-2 rounded-xl bg-[#E50920] hover:bg-[#CC081C] disabled:opacity-60 text-white text-sm font-bold cursor-pointer">
            {saving ? 'Saving...' : 'Save Preferences'}
          </button>
        </div>
      </Modal>

      <Modal open={modal === 'privacy'} title="Privacy Settings" onClose={() => setModal(null)} maxWidthClass="max-w-sm">
        <div className="space-y-3 text-sm">
          {error && <div className="p-2.5 rounded-xl bg-[#FFF0F2] text-xs text-[#B80016] font-medium">{error}</div>}
          <label className="flex items-center gap-2.5 cursor-pointer">
            <input type="checkbox" checked={privacyPublic} onChange={(e) => setPrivacyPublic(e.target.checked)} className="accent-[#E50920]" />
            Allow seekers/donors to discover my profile in Find Blood Donors
          </label>
          <button type="button" disabled={saving} onClick={handlePrefsSave} className="w-full h-10 mt-2 rounded-xl bg-[#E50920] hover:bg-[#CC081C] disabled:opacity-60 text-white text-sm font-bold cursor-pointer">
            {saving ? 'Saving...' : 'Save Privacy Settings'}
          </button>
        </div>
      </Modal>

      <Modal open={modal === 'account'} title="Account Summary" onClose={() => setModal(null)} maxWidthClass="max-w-sm">
        <div className="space-y-2 text-sm">
          <InfoRow k="Name" v={user.fullName} />
          <InfoRow k="Email" v={user.email} />
          <InfoRow k="Role" v={user.role} />
          <InfoRow k="Status" v={user.status} />
          <InfoRow k="City" v={user.city} />
        </div>
      </Modal>

      <Modal open={modal === 'delete'} title="Delete Account" onClose={() => setModal(null)} maxWidthClass="max-w-sm">
        <p className="text-sm text-[#191919]">Are you sure you want to permanently delete your account? This action cannot be undone.</p>
        <div className="flex gap-3 mt-5">
          <button type="button" disabled={saving} onClick={() => setModal(null)} className="flex-1 h-10 rounded-xl border border-[#EAEAEE] disabled:opacity-60 text-sm font-bold cursor-pointer">Cancel</button>
          <button type="button" disabled={saving} onClick={handleDeleteAccount} className="flex-1 h-10 rounded-xl bg-[#E50920] hover:bg-[#CC081C] disabled:opacity-60 text-white text-sm font-bold cursor-pointer">
            {saving ? 'Deleting...' : 'Delete'}
          </button>
        </div>
      </Modal>
    </div>
  );
};

const SettingRow: React.FC<{ icon: React.ReactNode; label: string; onClick: () => void }> = ({ icon, label, onClick }) => (
  <button
    type="button"
    onClick={onClick}
    className="w-full flex items-center justify-between py-3.5 px-2 hover:bg-[#FFF5F6] rounded-xl transition-colors cursor-pointer"
  >
    <span className="flex items-center gap-3 text-sm font-bold text-[#191919]">
      <span className="text-[#E50920]">{icon}</span>
      {label}
    </span>
    <ChevronRight size={18} className="text-[#66666E]" />
  </button>
);

export const InfoRow: React.FC<{ k: string; v: string }> = ({ k, v }) => (
  <div className="flex items-center justify-between gap-4">
    <span className="text-[#66666E] font-medium">{k} :</span>
    <span className="text-[#191919] font-bold text-right">{v || '-'}</span>
  </div>
);
