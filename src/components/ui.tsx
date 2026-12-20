import React, { useEffect, useState } from 'react';
import { AlertCircle, Camera, ChevronRight, LogOut, Menu, X } from 'lucide-react';
import { BLOOD_GROUPS } from '../types';
import type { BloodGroup, RequestUrgency, User } from '../types';
import { apiRequest } from '../lib/api';
import { formatRoleLabel, getAvatarSrc, getInitials, todayPlusDays } from '../lib/format';
import { PWAInstallButton } from './PWAControls';

export const EcgWave: React.FC<{ className?: string }> = ({ className = '' }) => (
  <svg
    viewBox="0 0 240 44"
    fill="none"
    className={`pointer-events-none select-none ${className}`}
    aria-hidden="true"
  >
    <path
      d="M0 24 L52 24 L62 17 L72 24 L80 31 L92 4 L104 38 L114 24 L132 18 L146 24 L240 24"
      stroke="#E50920"
      strokeOpacity="0.55"
      strokeWidth="2.4"
      strokeLinecap="round"
      strokeLinejoin="round"
    />
  </svg>
);

export const StatusBadge: React.FC<{ status: string; variant?: 'solidRed' }> = ({ status, variant }) => {
  const s = status || '';
  if (variant === 'solidRed' || s === 'Emergency') {
    return (
      <span className="inline-flex items-center px-3 py-1 rounded-full text-xs font-bold bg-[#E50920] text-white whitespace-nowrap">
        {s}
      </span>
    );
  }
  const map: Record<string, string> = {
    'Active': 'bg-[#EEFBF3] text-[#159447] border border-[#BFE7CD]',
    'Available to Donate': 'bg-[#EEFBF3] text-[#159447] border border-[#BFE7CD]',
    'Completed': 'bg-[#EEFBF3] text-[#159447] border border-[#BFE7CD]',
    'Registration Open': 'bg-[#EEFBF3] text-[#159447] border border-[#BFE7CD]',
    'Camp': 'bg-[#159447] text-white',
    'In Progress': 'bg-[#EFF7FF] text-[#1E78D6] border border-[#C7E1FA]',
    'Awareness': 'bg-[#1E78D6] text-white',
    'Blood Seeker': 'bg-[#EFF7FF] text-[#1E78D6] border border-[#C7E1FA]',
    'Administrator': 'bg-[#FFE3E7] text-[#B80016] border border-[#F1D4D8]',
    'Pending': 'bg-[#FFF3DB] text-[#B45309] border border-[#FDE68A]',
    'Inactive': 'bg-[#FFF0F2] text-[#B80016] border border-[#F1D4D8]',
    'Unavailable': 'bg-[#FFF0F2] text-[#B80016] border border-[#F1D4D8]',
    'Cancelled': 'bg-[#F3F4F6] text-[#66666E] border border-[#E5E7EB]',
    'Closed': 'bg-[#F3F4F6] text-[#66666E] border border-[#E5E7EB]',
  };
  const cls = map[s] || 'bg-[#FFE3E7] text-[#B80016] border border-[#F1D4D8]';
  return (
    <span className={`inline-flex items-center px-3 py-1 rounded-full text-xs font-bold whitespace-nowrap ${cls}`}>
      {s}
    </span>
  );
};

export const StatCard: React.FC<{
  icon: React.ReactNode;
  label: string;
  value: string | number;
  valueColor?: string;
}> = ({ icon, label, value, valueColor = '#191919' }) => (
  <div className="bg-white rounded-2xl border border-[#F1D4D8] shadow-sm px-5 py-5 flex items-center gap-4">
    <div className="w-12 h-12 rounded-xl bg-[#FFF0F2] flex items-center justify-center shrink-0 text-[#E50920]">
      {icon}
    </div>
    <div className="min-w-0">
      <div className="text-2xl font-bold leading-tight truncate tabular-nums" style={{ color: valueColor }}>
        {value}
      </div>
      <div className="text-xs font-medium text-[#66666E] mt-0.5 truncate">{label}</div>
    </div>
  </div>
);

export const ErrorBanner: React.FC<{
  message: string;
  onRetry?: () => void;
  onDismiss?: () => void;
}> = ({ message, onRetry, onDismiss }) => {
  if (!message) return null;
  return (
    <div
      role="alert"
      className="p-3.5 rounded-xl bg-[#FFF0F2] border border-[#F1D4D8] text-xs font-medium text-[#9E0F24] flex flex-wrap items-center justify-between gap-3"
    >
      <div className="flex items-center gap-2 min-w-0">
        <AlertCircle size={15} className="shrink-0 text-[#C8102E]" />
        <span className="break-words">{message}</span>
      </div>
      <div className="flex items-center gap-2 shrink-0">
        {onRetry && (
          <button
            type="button"
            onClick={onRetry}
            className="px-2.5 py-1 rounded-lg bg-white border border-[#EFC3CC] text-[#A80D24] font-semibold hover:bg-[#FDF2F4] cursor-pointer"
          >
            Retry
          </button>
        )}
        {onDismiss && (
          <button
            type="button"
            onClick={onDismiss}
            className="underline font-semibold hover:text-[#7F0A1B] cursor-pointer"
          >
            Dismiss
          </button>
        )}
      </div>
    </div>
  );
};

export const EmptyState: React.FC<{
  icon: React.ReactNode;
  title: string;
  description: string;
  actionLabel?: string;
  onAction?: () => void;
}> = ({ icon, title, description, actionLabel, onAction }) => (
  <div className="bg-white rounded-2xl border border-[#EFEAE8] px-6 py-10 flex flex-col items-center text-center">
    <div className="w-12 h-12 rounded-xl bg-[#FDF2F4] text-[#C8102E] flex items-center justify-center mb-3">
      {icon}
    </div>
    <h3 className="text-sm font-bold text-[#141416]">{title}</h3>
    <p className="text-xs text-[#6B6B76] mt-1 max-w-sm leading-relaxed">{description}</p>
    {actionLabel && onAction && (
      <button
        type="button"
        onClick={onAction}
        className="mt-4 px-4 h-9 rounded-xl bg-[#C8102E] hover:bg-[#A80D24] text-white text-xs font-semibold cursor-pointer"
      >
        {actionLabel}
      </button>
    )}
  </div>
);

export const BrandMark: React.FC<{ size?: number }> = ({ size = 36 }) => (
  <div
    className="shrink-0 rounded-xl bg-gradient-to-br from-[#DC1430] to-[#9E0A1D] flex items-center justify-center shadow-[0_1px_2px_rgba(158,10,29,0.28),inset_0_1px_0_rgba(255,255,255,0.18)]"
    style={{ width: size, height: size }}
    aria-hidden="true"
  >
    <svg
      width={Math.round(size * 0.56)}
      height={Math.round(size * 0.56)}
      viewBox="0 0 24 24"
      fill="none"
    >
      <path
        d="M12 2.75C12 2.75 5.25 10.1 5.25 14.5C5.25 18.23 8.27 21.25 12 21.25C15.73 21.25 18.75 18.23 18.75 14.5C18.75 10.1 12 2.75 12 2.75Z"
        fill="#FFFFFF"
      />
      <path
        d="M10.2 14.6H13.8M12 12.8V16.4"
        stroke="#B80016"
        strokeWidth="1.9"
        strokeLinecap="round"
      />
    </svg>
  </div>
);

export const AvatarCircle: React.FC<{
  user: Pick<User, 'fullName' | 'gender' | 'profileImage'>;
  size?: number;
  editable?: boolean;
  onSelectImage?: (file: File) => void;
}> = ({ user, size = 76, editable = false, onSelectImage }) => {
  const [imgFailed, setImgFailed] = useState(false);
  const src = getAvatarSrc(user.profileImage, user.gender);
  const showImage = Boolean(src) && !imgFailed;
  const initials = getInitials(user.fullName);
  const fontSize = Math.max(12, Math.round(size * 0.36));

  return (
    <label
      className={`relative inline-flex shrink-0 ${editable ? 'cursor-pointer group' : ''}`}
      style={{ width: size, height: size }}
      title={editable ? 'Click to change profile picture' : user.fullName}
    >
      {showImage ? (
        <img
          src={src}
          alt={user.fullName}
          referrerPolicy="no-referrer"
          onError={() => setImgFailed(true)}
          className="w-full h-full rounded-full object-cover border border-[#E6DCE0] bg-[#F8F5F6]"
        />
      ) : (
        <span
          className="w-full h-full rounded-full bg-gradient-to-br from-[#FDECEF] to-[#F7D5DC] border border-[#EFC3CC] text-[#9E0F24] font-semibold flex items-center justify-center select-none tracking-[-0.02em]"
          style={{ fontSize, fontFamily: 'var(--font-display)' }}
          aria-label={user.fullName}
        >
          {initials}
        </span>
      )}
      {editable && (
        <>
          <span className="absolute bottom-0 right-0 w-8 h-8 rounded-full bg-[#C8102E] text-white flex items-center justify-center border-2 border-white shadow-sm group-hover:bg-[#A80D24] transition-colors">
            <Camera size={14} />
          </span>
          <input
            type="file"
            accept="image/png,image/jpeg,image/webp"
            className="hidden"
            onChange={(e) => {
              const f = e.target.files?.[0];
              if (f && onSelectImage) {
                setImgFailed(false);
                onSelectImage(f);
              }
              e.currentTarget.value = '';
            }}
          />
        </>
      )}
    </label>
  );
};

export interface NavItemDef {
  key: string;
  label: string;
  icon: React.ReactNode;
  section?: string;
}

export const Sidebar: React.FC<{
  items: NavItemDef[];
  activeKey: string;
  user: User;
  mobileOpen?: boolean;
  onMobileClose?: () => void;
  onNavigate: (key: string) => void;
  onLogoutClick: () => void;
}> = ({ items, activeKey, user, mobileOpen = false, onMobileClose, onNavigate, onLogoutClick }) => {
  const navItems = items.filter((item) => item.key !== 'Logout');
  const portalLabel =
    user.role === 'ADMIN'
      ? 'Admin Console'
      : user.role === 'SEEKER'
        ? 'Seeker Portal'
        : 'Donor Portal';

  useEffect(() => {
    if (!mobileOpen) return;
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onMobileClose?.();
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [mobileOpen, onMobileClose]);

  const groups: Array<{ label: string | null; items: NavItemDef[] }> = [];
  for (const item of navItems) {
    const label = item.section ?? null;
    const prev = groups[groups.length - 1];
    if (prev && prev.label === label) {
      prev.items.push(item);
    } else {
      groups.push({ label, items: [item] });
    }
  }

  const handleSelect = (key: string) => {
    onNavigate(key);
    onMobileClose?.();
  };

  const sidebarBody = (
    <div className="flex flex-col h-full bg-white">
      {/* Brand Lockup */}
      <div className="px-5 h-[68px] border-b border-[#F2ECEE] flex items-center justify-between gap-2 shrink-0">
        <div className="flex items-center gap-3 min-w-0">
          <BrandMark size={36} />
          <div className="min-w-0 leading-tight">
            <div
              className="text-[14.5px] font-bold text-[#141416] tracking-[-0.02em] truncate"
              style={{ fontFamily: 'var(--font-display)' }}
            >
              Blood Donor Finder
            </div>
            <div className="text-[11.5px] font-medium text-[#757580] truncate mt-0.5">
              {portalLabel}
            </div>
          </div>
        </div>
        {onMobileClose && (
          <button
            type="button"
            onClick={onMobileClose}
            className="lg:hidden p-2 rounded-lg text-[#6B6B76] hover:bg-[#F7F5F6] hover:text-[#141416] cursor-pointer"
            aria-label="Close navigation menu"
          >
            <X size={18} />
          </button>
        )}
      </div>

      {/* Grouped Navigation */}
      <nav aria-label="Sidebar navigation" className="flex-1 overflow-y-auto px-3 py-4 space-y-5">
        {groups.map((group, gi) => (
          <div key={group.label ?? `group-${gi}`} className="space-y-0.5">
            {group.label && (
              <div className="px-3 pb-1.5 text-[11px] font-medium text-[#8C8C96]">
                {group.label}
              </div>
            )}
            {group.items.map((item) => {
              const isActive = activeKey === item.key;
              return (
                <button
                  key={item.key}
                  type="button"
                  onClick={() => handleSelect(item.key)}
                  aria-current={isActive ? 'page' : undefined}
                  className={`group w-full min-h-[42px] lg:min-h-[40px] flex items-center gap-2.5 px-3 rounded-lg text-[13.5px] transition-all duration-150 text-left cursor-pointer focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#C8102E]/30 ${
                    isActive
                      ? 'bg-[#FDF2F4] text-[#A80D24] font-semibold ring-1 ring-inset ring-[#F4D0D7]'
                      : 'text-[#43434C] hover:bg-[#F7F5F6] hover:text-[#141416] font-medium'
                  }`}
                >
                  <span
                    className={`shrink-0 transition-colors duration-150 ${
                      isActive ? 'text-[#C8102E]' : 'text-[#767680] group-hover:text-[#A80D24]'
                    }`}
                  >
                    {item.icon}
                  </span>
                  <span className="truncate whitespace-nowrap">{item.label}</span>
                </button>
              );
            })}
          </div>
        ))}
      </nav>

      {/* Account Summary & Actions */}
      <div className="border-t border-[#F0EAEB] p-3 space-y-2 shrink-0 bg-[#FCFBFC]">
        <button
          type="button"
          onClick={() => handleSelect('My Profile')}
          className="w-full flex items-center gap-3 p-2 rounded-lg hover:bg-[#F4F0F2] transition-colors text-left cursor-pointer focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#C8102E]/30"
          title="View profile"
        >
          <AvatarCircle user={user} size={38} />
          <div className="min-w-0 flex-1 leading-tight">
            <div className="text-[13.5px] font-semibold text-[#141416] truncate">
              {user.fullName}
            </div>
            <div className="text-[11.5px] text-[#757580] truncate mt-0.5">
              {formatRoleLabel(user.role)}
            </div>
          </div>
          <ChevronRight size={15} className="text-[#9E9EA8] shrink-0" />
        </button>

        <PWAInstallButton variant="sidebar" />

        <button
          type="button"
          onClick={() => {
            onMobileClose?.();
            onLogoutClick();
          }}
          className="w-full h-9 rounded-lg border border-[#E5E0E2] bg-white hover:bg-[#FDF2F4] hover:border-[#EFC3CC] hover:text-[#A80D24] text-[#4A4A54] text-[13px] font-medium flex items-center justify-center gap-2 transition-colors duration-150 cursor-pointer focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#C8102E]/30"
        >
          <LogOut size={15} />
          <span>Sign out</span>
        </button>
      </div>
    </div>
  );

  return (
    <>
      {/* Desktop persistent sidebar */}
      <aside className="hidden lg:flex w-[256px] shrink-0 border-r border-[#EAE5E7] flex-col h-screen sticky top-0">
        {sidebarBody}
      </aside>

      {/* Mobile / Tablet slide-over drawer */}
      {mobileOpen && (
        <div
          className="fixed inset-0 z-40 lg:hidden flex"
          role="dialog"
          aria-modal="true"
          aria-label="Navigation menu"
        >
          <div
            className="fixed inset-0 bg-black/40 transition-opacity"
            onClick={onMobileClose}
            aria-hidden="true"
          />
          <aside className="relative z-10 w-[272px] max-w-[82vw] h-full shadow-2xl border-r border-[#EAE5E7]">
            {sidebarBody}
          </aside>
        </div>
      )}
    </>
  );
};

export const TopHeaderBar: React.FC<{
  icon: React.ReactNode;
  title: string;
  onOpenMenu?: () => void;
}> = ({ icon, title, onOpenMenu }) => (
  <header className="sticky top-0 z-20 lg:static bg-[#FFFAFB]/95 lg:bg-transparent backdrop-blur-sm lg:backdrop-blur-none border-b border-[#EFEAE8] lg:border-b-0 px-4 sm:px-6 h-14 lg:h-auto lg:pt-5 lg:pb-3 flex items-center justify-between gap-3 shrink-0">
    <div className="flex items-center gap-2.5 sm:gap-3 min-w-0">
      {onOpenMenu && (
        <button
          type="button"
          onClick={onOpenMenu}
          className="lg:hidden w-10 h-10 -ml-1 rounded-lg flex items-center justify-center text-[#43434C] hover:bg-[#F7F5F6] hover:text-[#141416] cursor-pointer shrink-0"
          aria-label="Open navigation menu"
        >
          <Menu size={20} />
        </button>
      )}
      <span className="text-[#C8102E] shrink-0">{icon}</span>
      <h1 className="text-[18px] sm:text-[21px] font-bold text-[#141416] truncate">{title}</h1>
    </div>
  </header>
);

export const Modal: React.FC<{
  open: boolean;
  title: string;
  onClose: () => void;
  children: React.ReactNode;
  maxWidthClass?: string;
}> = ({ open, title, onClose, children, maxWidthClass = 'max-w-lg' }) => {
  useEffect(() => {
    if (!open) return;
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [open, onClose]);

  if (!open) return null;
  return (
    <div
      className="fixed inset-0 z-50 bg-black/45 flex items-center justify-center p-3 sm:p-4"
      onClick={onClose}
      role="dialog"
      aria-modal="true"
      aria-label={title}
    >
      <div
        className={`bg-white rounded-2xl shadow-xl border border-[#EAE5E7] w-full ${maxWidthClass} max-h-[90vh] flex flex-col`}
        onClick={(e) => e.stopPropagation()}
      >
        <div className="px-5 sm:px-6 py-4 border-b border-[#EFEAE8] flex items-center justify-between shrink-0">
          <h2 className="text-base font-bold text-[#141416] truncate pr-2">{title}</h2>
          <button
            type="button"
            onClick={onClose}
            className="p-1.5 rounded-lg text-[#66666E] hover:bg-[#FDF2F4] hover:text-[#C8102E] cursor-pointer shrink-0"
            aria-label="Close"
          >
            <X size={18} />
          </button>
        </div>
        <div className="p-5 sm:p-6 overflow-y-auto">{children}</div>
      </div>
    </div>
  );
};

export const LogoutModal: React.FC<{
  open: boolean;
  onCancel: () => void;
  onConfirm: () => void;
}> = ({ open, onCancel, onConfirm }) => (
  <Modal open={open} title="Confirm Logout" onClose={onCancel} maxWidthClass="max-w-sm">
    <div className="text-center">
      <div className="w-16 h-16 mx-auto mb-4 rounded-2xl bg-[#FFF0F2] flex items-center justify-center text-[#E50920]">
        <LogOut size={30} />
      </div>
      <p className="text-sm font-bold text-[#191919]">Are you sure you want to logout?</p>
      <p className="text-xs text-[#66666E] mt-1">You will be returned to the sign-in screen.</p>
      <div className="flex gap-3 mt-6">
        <button
          type="button"
          onClick={onCancel}
          className="flex-1 h-10 rounded-xl border border-[#EAEAEE] bg-white hover:bg-[#F9FAFB] text-sm font-bold text-[#191919] cursor-pointer"
        >
          Cancel
        </button>
        <button
          type="button"
          onClick={onConfirm}
          className="flex-1 h-10 rounded-xl bg-[#E50920] hover:bg-[#CC081C] text-white text-sm font-bold cursor-pointer"
        >
          Logout
        </button>
      </div>
    </div>
  </Modal>
);

export const NewRequestModal: React.FC<{
  open: boolean;
  defaultCity: string;
  onClose: () => void;
  onCreated: () => void;
}> = ({ open, defaultCity, onClose, onCreated }) => {
  const [patientName, setPatientName] = useState('');
  const [bloodGroup, setBloodGroup] = useState<BloodGroup>('O+');
  const [hospitalName, setHospitalName] = useState('');
  const [city, setCity] = useState(defaultCity);
  const [unitsRequired, setUnitsRequired] = useState(1);
  const [requiredDate, setRequiredDate] = useState(todayPlusDays(1));
  const [urgency, setUrgency] = useState<RequestUrgency>('Emergency');
  const [notes, setNotes] = useState('');
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (open) {
      setError('');
      setCity((prev) => prev || defaultCity || '');
      setRequiredDate((prev) => prev || todayPlusDays(1));
    }
  }, [open, defaultCity]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    if (!patientName.trim() || !hospitalName.trim() || !city.trim() || !requiredDate) {
      setError('Please fill all required fields with a valid date.');
      return;
    }
    setSaving(true);
    try {
      await apiRequest('/api/requests', {
        method: 'POST',
        body: JSON.stringify({
          patientName,
          bloodGroup,
          hospitalName,
          city,
          unitsRequired,
          requiredDate,
          urgency,
          notes,
        }),
      });
      setPatientName('');
      setHospitalName('');
      setNotes('');
      setUnitsRequired(1);
      onCreated();
      onClose();
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setSaving(false);
    }
  };

  return (
    <Modal open={open} title="New Blood Request" onClose={onClose}>
      <form onSubmit={handleSubmit} className="space-y-3.5">
        {error && (
          <div className="p-3 rounded-xl bg-[#FFF0F2] border border-[#F1D4D8] text-xs font-medium text-[#B80016]">
            {error}
          </div>
        )}
        <div>
          <label className="block text-xs font-bold text-[#191919] mb-1">Patient Name *</label>
          <input
            type="text"
            value={patientName}
            onChange={(e) => setPatientName(e.target.value)}
            placeholder="Patient Name"
            className="w-full h-10 px-3 rounded-xl border border-[#EAEAEE] focus:border-[#E50920] focus:outline-none text-sm"
          />
        </div>
        <div className="grid grid-cols-2 gap-3">
          <div>
            <label className="block text-xs font-bold text-[#191919] mb-1">Blood Group *</label>
            <select
              value={bloodGroup}
              onChange={(e) => setBloodGroup(e.target.value as BloodGroup)}
              className="w-full h-10 px-3 rounded-xl border border-[#EAEAEE] focus:border-[#E50920] focus:outline-none text-sm bg-white"
            >
              {BLOOD_GROUPS.map((bg) => (
                <option key={bg} value={bg}>{bg}</option>
              ))}
            </select>
          </div>
          <div>
            <label className="block text-xs font-bold text-[#191919] mb-1">Units Required *</label>
            <input
              type="number"
              min={1}
              max={20}
              value={unitsRequired}
              onChange={(e) => setUnitsRequired(Number(e.target.value))}
              className="w-full h-10 px-3 rounded-xl border border-[#EAEAEE] focus:border-[#E50920] focus:outline-none text-sm"
            />
          </div>
        </div>
        <div>
          <label className="block text-xs font-bold text-[#191919] mb-1">Hospital Name *</label>
          <input
            type="text"
            value={hospitalName}
            onChange={(e) => setHospitalName(e.target.value)}
            placeholder="Hospital Name"
            className="w-full h-10 px-3 rounded-xl border border-[#EAEAEE] focus:border-[#E50920] focus:outline-none text-sm"
          />
        </div>
        <div className="grid grid-cols-2 gap-3">
          <div>
            <label className="block text-xs font-bold text-[#191919] mb-1">City *</label>
            <input
              type="text"
              value={city}
              onChange={(e) => setCity(e.target.value)}
              placeholder="City"
              className="w-full h-10 px-3 rounded-xl border border-[#EAEAEE] focus:border-[#E50920] focus:outline-none text-sm"
            />
          </div>
          <div>
            <label className="block text-xs font-bold text-[#191919] mb-1">Required Date *</label>
            <input
              type="date"
              value={requiredDate}
              onChange={(e) => setRequiredDate(e.target.value)}
              className="w-full h-10 px-3 rounded-xl border border-[#EAEAEE] focus:border-[#E50920] focus:outline-none text-sm"
            />
          </div>
        </div>
        <div>
          <label className="block text-xs font-bold text-[#191919] mb-1">Urgency *</label>
          <select
            value={urgency}
            onChange={(e) => setUrgency(e.target.value as RequestUrgency)}
            className="w-full h-10 px-3 rounded-xl border border-[#EAEAEE] focus:border-[#E50920] focus:outline-none text-sm bg-white"
          >
            <option value="Emergency">Emergency</option>
            <option value="Normal">Normal</option>
          </select>
        </div>
        <div>
          <label className="block text-xs font-bold text-[#191919] mb-1">Notes</label>
          <input
            type="text"
            value={notes}
            onChange={(e) => setNotes(e.target.value)}
            placeholder="Optional medical notes"
            className="w-full h-10 px-3 rounded-xl border border-[#EAEAEE] focus:border-[#E50920] focus:outline-none text-sm"
          />
        </div>
        <div className="flex justify-end gap-2.5 pt-3 border-t border-[#F1D4D8]">
          <button
            type="button"
            onClick={onClose}
            className="px-4 h-10 rounded-xl border border-[#EAEAEE] text-sm font-bold text-[#191919] hover:bg-[#F9FAFB] cursor-pointer"
          >
            Cancel
          </button>
          <button
            type="submit"
            disabled={saving}
            className="px-5 h-10 rounded-xl bg-[#E50920] hover:bg-[#CC081C] disabled:opacity-60 text-white text-sm font-bold cursor-pointer"
          >
            {saving ? 'Submitting...' : 'Submit Request'}
          </button>
        </div>
      </form>
    </Modal>
  );
};
