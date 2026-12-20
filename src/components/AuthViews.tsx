import React, { useState } from 'react';
import { ArrowLeft, Droplet, Heart, Lock } from 'lucide-react';
import { BLOOD_GROUPS } from '../types';
import type { BloodGroup, User } from '../types';
import { apiRequest, setStoredToken } from '../lib/api';
import { todayPlusDays } from '../lib/format';
import { BrandMark, EcgWave, ErrorBanner, Modal } from './ui';
import { PWAInstallButton } from './PWAControls';

export const WelcomeView: React.FC<{
  onOpenLogin: () => void;
  onOpenRegister: () => void;
}> = ({ onOpenLogin, onOpenRegister }) => (
  <div className="min-h-screen pink-wave-bg flex flex-col">
    {/* Top Bar */}
    <header className="max-w-6xl w-full mx-auto px-4 sm:px-6 py-4 sm:py-6 flex flex-wrap items-center justify-between gap-3">
      <div className="flex items-center gap-2.5 min-w-0">
        <BrandMark size={38} />
        <span className="text-[18px] sm:text-[21px] font-bold text-[#141416] tracking-[-0.02em] truncate">
          Blood Donor Finder
        </span>
      </div>
      <div className="flex items-center gap-2 sm:gap-3 shrink-0">
        <PWAInstallButton variant="subtle" />
        <button
          type="button"
          onClick={onOpenLogin}
          className="px-4 sm:px-5 h-10 rounded-xl border border-[#F1D4D8] bg-[#FFE3E7]/70 hover:bg-[#FFE3E7] text-[#A80D24] text-sm font-semibold transition-colors whitespace-nowrap shrink-0 cursor-pointer"
        >
          Sign In
        </button>
        <button
          type="button"
          onClick={onOpenRegister}
          className="px-4 sm:px-5 h-10 rounded-xl bg-[#C8102E] hover:bg-[#A80D24] text-white text-sm font-semibold transition-colors shadow-sm whitespace-nowrap shrink-0 cursor-pointer"
        >
          Create Account
        </button>
      </div>
    </header>

    {/* Hero Section */}
    <main className="flex-1 max-w-6xl w-full mx-auto px-6 py-8 grid grid-cols-1 lg:grid-cols-12 gap-8 items-center">
      <div className="lg:col-span-7 space-y-5">
        <div className="inline-flex items-center gap-2 px-4 py-1.5 rounded-full bg-[#FFE3E7] text-[#B80016] text-sm font-bold">
          <Heart size={15} fill="#E50920" stroke="#E50920" />
          Donate Blood, Save Lives
        </div>

        <h1 className="text-4xl sm:text-5xl font-extrabold leading-tight tracking-tight">
          <span className="text-[#191919]">SMART BLOOD</span>
          <br />
          <span className="text-[#E50920]">DONOR FINDER</span>
        </h1>

        <p className="text-xl font-bold text-[#B80016]">Donate Blood, Save Lives</p>

        <p className="text-[15px] text-[#66666E] max-w-xl leading-relaxed">
          Welcome to the Smart Blood Donor Finder platform. Connect quickly with verified blood
          donors, submit urgent blood requests, manage hospital bloodstock, and register for
          upcoming community donation camps.
        </p>

        <div className="flex flex-wrap items-center gap-3 pt-2">
          <button
            type="button"
            onClick={onOpenLogin}
            className="px-6 h-11 rounded-xl bg-[#E50920] hover:bg-[#CC081C] text-white text-sm font-bold flex items-center gap-2 shadow-sm transition-colors cursor-pointer"
          >
            <Droplet size={16} fill="white" />
            Get Started
          </button>
          <button
            type="button"
            onClick={onOpenLogin}
            className="px-6 h-11 rounded-xl border border-[#F1D4D8] bg-[#FFE3E7]/70 hover:bg-[#FFE3E7] text-[#B80016] text-sm font-bold transition-colors cursor-pointer"
          >
            Login
          </button>
          <button
            type="button"
            onClick={onOpenRegister}
            className="px-6 h-11 rounded-xl bg-[#159447] hover:bg-[#117a3a] text-white text-sm font-bold shadow-sm transition-colors cursor-pointer"
          >
            Create Account
          </button>
        </div>
      </div>

      {/* Right Visual Showcase Card */}
      <div className="lg:col-span-5">
        <div className="bg-gradient-to-b from-white to-[#FFF5F6] rounded-3xl border border-[#F1D4D8] shadow-md p-6">
          <div className="flex items-center justify-center gap-4 py-6">
            <img
              src="/assets/illustrations/blood_drop_raw.jpg"
              alt="Blood Drop"
              className="w-36 h-44 object-contain mix-blend-multiply"
            />
            <img
              src="/assets/illustrations/blood_bag_heart_raw.jpg"
              alt="Blood Bag and Heart"
              className="w-44 h-44 object-contain mix-blend-multiply"
            />
          </div>
          <div className="bg-white rounded-2xl border border-[#F1D4D8] py-3 px-4 flex items-center justify-center gap-2.5 text-sm font-bold text-[#191919]">
            <Heart size={18} fill="#E50920" stroke="#E50920" />
            Your one donation can save up to 3 lives
            <Heart size={18} fill="#E50920" stroke="#E50920" />
          </div>
        </div>
      </div>
    </main>

    <div className="max-w-6xl w-full mx-auto px-6 pb-5">
      <EcgWave className="w-full h-9 opacity-60" />
    </div>
  </div>
);

export const LoginView: React.FC<{
  prefillEmail?: string;
  prefillRole?: string;
  notice?: string;
  onSuccess: (user: User) => void;
  onOpenRegister: () => void;
  onBackWelcome: () => void;
}> = ({ prefillEmail = '', prefillRole = 'Donor', notice = '', onSuccess, onOpenRegister, onBackWelcome }) => {
  const [role, setRole] = useState(prefillRole || 'Donor');
  const [email, setEmail] = useState(prefillEmail);
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const [forgotOpen, setForgotOpen] = useState(false);
  const [fpEmail, setFpEmail] = useState('');
  const [fpMobile, setFpMobile] = useState('');
  const [fpNewPass, setFpNewPass] = useState('');
  const [fpMsg, setFpMsg] = useState('');
  const [fpErr, setFpErr] = useState('');
  const [fpSaving, setFpSaving] = useState(false);

  const handleLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const data = await apiRequest<{ token: string; user: User }>('/api/auth/login', {
        method: 'POST',
        body: JSON.stringify({ email, password, role }),
      });
      setStoredToken(data.token);
      onSuccess(data.user);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setLoading(false);
    }
  };

  const handleForgotSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setFpErr('');
    setFpMsg('');
    setFpSaving(true);
    try {
      const data = await apiRequest<{ message: string }>('/api/auth/forgot-password', {
        method: 'POST',
        body: JSON.stringify({ email: fpEmail, mobile: fpMobile, newPassword: fpNewPass }),
      });
      setFpMsg(data.message);
      setFpNewPass('');
    } catch (err) {
      setFpErr((err as Error).message);
    } finally {
      setFpSaving(false);
    }
  };

  return (
    <div className="min-h-screen pink-wave-bg flex items-center justify-center p-4">
      <div className="w-full max-w-[840px] bg-white rounded-3xl border border-[#F1D4D8] shadow-lg p-5 sm:p-6 grid grid-cols-1 md:grid-cols-12 gap-6">
        {/* Left Brand Panel */}
        <div className="md:col-span-5 rounded-2xl bg-gradient-to-b from-[#FFF5F6] to-[#FFE0E5] p-6 flex flex-col items-center justify-center text-center">
          <img
            src="/assets/illustrations/blood_drop_raw.jpg"
            alt="Blood Drop"
            className="w-24 h-28 object-contain mix-blend-multiply"
          />
          <img
            src="/assets/illustrations/blood_bag_heart_raw.jpg"
            alt="Blood Bag"
            className="w-32 h-32 object-contain mix-blend-multiply -mt-2"
          />
          <h2 className="text-base font-bold text-[#B80016] mt-3">Smart Blood Donor Finder</h2>
          <p className="text-xs text-[#66666E] mt-1.5 leading-relaxed">
            Donate Blood, Save Lives.
            <br />
            Sign in as Donor, Blood Seeker, or Admin.
          </p>
        </div>

        {/* Right Form Panel */}
        <div className="md:col-span-7 flex flex-col justify-center px-1 sm:px-2">
          <h1 className="text-2xl font-bold text-[#191919]">Welcome Back</h1>
          <p className="text-sm text-[#66666E] mt-0.5 mb-5">Sign in to access your dashboard</p>

          {notice && !error && (
            <div className="mb-3 p-3 rounded-xl bg-[#EEFBF3] border border-[#BFE7CD] text-xs font-semibold text-[#159447]">
              {notice}
            </div>
          )}

          {error && (
            <div className="mb-3">
              <ErrorBanner message={error} onDismiss={() => setError('')} />
            </div>
          )}

          <form onSubmit={handleLogin} className="space-y-3.5">
            <div>
              <label className="block text-xs font-bold text-[#191919] mb-1">Sign in as</label>
              <select
                value={role}
                onChange={(e) => setRole(e.target.value)}
                className="w-full h-10 px-3 rounded-xl border border-[#EAEAEE] focus:border-[#E50920] focus:outline-none text-sm bg-white"
              >
                <option value="Donor">Donor</option>
                <option value="Blood Seeker">Blood Seeker</option>
                <option value="Admin">Admin</option>
              </select>
            </div>

            <div>
              <label className="block text-xs font-bold text-[#191919] mb-1">Email Address</label>
              <input
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="Enter your registered email"
                className="w-full h-10 px-3 rounded-xl border border-[#EAEAEE] focus:border-[#E50920] focus:outline-none text-sm"
                required
              />
            </div>

            <div>
              <label className="block text-xs font-bold text-[#191919] mb-1">Password</label>
              <input
                type={showPassword ? 'text' : 'password'}
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="Enter your password"
                className="w-full h-10 px-3 rounded-xl border border-[#EAEAEE] focus:border-[#E50920] focus:outline-none text-sm"
                required
              />
            </div>

            <div className="flex items-center justify-between text-xs">
              <label className="flex items-center gap-1.5 text-[#66666E] cursor-pointer">
                <input
                  type="checkbox"
                  checked={showPassword}
                  onChange={(e) => setShowPassword(e.target.checked)}
                  className="accent-[#E50920]"
                />
                Show Password
              </label>
              <button
                type="button"
                onClick={() => {
                  setFpEmail(email);
                  setFpErr('');
                  setFpMsg('');
                  setForgotOpen(true);
                }}
                className="font-bold text-[#E50920] hover:underline cursor-pointer"
              >
                Forgot Password?
              </button>
            </div>

            <button
              type="submit"
              disabled={loading}
              className="w-full h-11 rounded-xl bg-[#E50920] hover:bg-[#CC081C] disabled:opacity-60 text-white text-sm font-bold flex items-center justify-center gap-2 shadow-sm transition-colors cursor-pointer"
            >
              <Lock size={15} />
              {loading ? 'Signing In...' : 'Sign In'}
            </button>
          </form>

          <div className="mt-4 pt-3 border-t border-[#F0EAEB] text-center">
            <p className="text-xs text-[#6B6B76]">
              New to Blood Donor Finder? Create a Donor, Blood Seeker, or Admin account to get started.
            </p>
          </div>

          <div className="mt-4 flex items-center justify-center gap-3 text-xs text-[#66666E]">
            <button
              type="button"
              onClick={onBackWelcome}
              className="flex items-center gap-1 hover:text-[#191919] cursor-pointer"
            >
              <ArrowLeft size={13} /> Back
            </button>
            <span>Don&apos;t have an account?</span>
            <button
              type="button"
              onClick={onOpenRegister}
              className="font-bold text-[#E50920] hover:underline cursor-pointer"
            >
              Create Account
            </button>
          </div>
        </div>
      </div>

      {/* Forgot Password Modal */}
      <Modal open={forgotOpen} title="Reset Password" onClose={() => setForgotOpen(false)} maxWidthClass="max-w-md">
        <form onSubmit={handleForgotSubmit} className="space-y-3.5">
          {fpErr && (
            <div className="p-3 rounded-xl bg-[#FFF0F2] border border-[#F1D4D8] text-xs font-medium text-[#B80016]">
              {fpErr}
            </div>
          )}
          {fpMsg && (
            <div className="p-3 rounded-xl bg-[#EEFBF3] border border-[#BFE7CD] text-xs font-medium text-[#159447]">
              {fpMsg}
            </div>
          )}
          <div>
            <label className="block text-xs font-bold text-[#191919] mb-1">Registered Email</label>
            <input
              type="email"
              value={fpEmail}
              onChange={(e) => setFpEmail(e.target.value)}
              className="w-full h-10 px-3 rounded-xl border border-[#EAEAEE] text-sm"
              required
            />
          </div>
          <div>
            <label className="block text-xs font-bold text-[#191919] mb-1">Registered Mobile Number</label>
            <input
              type="text"
              value={fpMobile}
              onChange={(e) => setFpMobile(e.target.value)}
              className="w-full h-10 px-3 rounded-xl border border-[#EAEAEE] text-sm"
              required
            />
          </div>
          <div>
            <label className="block text-xs font-bold text-[#191919] mb-1">New Password (min 6 characters)</label>
            <input
              type="password"
              value={fpNewPass}
              onChange={(e) => setFpNewPass(e.target.value)}
              className="w-full h-10 px-3 rounded-xl border border-[#EAEAEE] text-sm"
              required
            />
          </div>
          <button
            type="submit"
            disabled={fpSaving}
            className="w-full h-10 rounded-xl bg-[#C8102E] hover:bg-[#A80D24] disabled:opacity-60 text-white text-sm font-semibold cursor-pointer"
          >
            {fpSaving ? 'Updating...' : 'Update Password'}
          </button>
        </form>
      </Modal>
    </div>
  );
};

export const RegisterView: React.FC<{
  onRegistered: (email: string, role: string, autoUser?: User) => void;
  onOpenLogin: () => void;
  onBackWelcome: () => void;
}> = ({ onRegistered, onOpenLogin, onBackWelcome }) => {
  const [accountType, setAccountType] = useState('Donor');
  const [fullName, setFullName] = useState('');
  const [dob, setDob] = useState('2000-05-12');
  const [gender, setGender] = useState('Female');
  const [mobile, setMobile] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [address, setAddress] = useState('');
  const [city, setCity] = useState('');
  const [state, setState] = useState('');
  const [pinCode, setPinCode] = useState('');

  // Donor
  const [bloodGroup, setBloodGroup] = useState<BloodGroup>('O+');
  const [availabilityStatus, setAvailabilityStatus] = useState('Available to Donate');
  const [lastDonationDate, setLastDonationDate] = useState('');

  // Seeker
  const [hospitalName, setHospitalName] = useState('');
  const [patientName, setPatientName] = useState('');
  const [unitsRequired, setUnitsRequired] = useState(1);
  const [requiredDate, setRequiredDate] = useState(todayPlusDays(1));

  // Admin
  const [department, setDepartment] = useState('Blood Bank Operations');
  const [designation, setDesignation] = useState('Administrator');

  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    if (password.length < 6) {
      setError('Password must be at least 6 characters long.');
      return;
    }
    if (password !== confirmPassword) {
      setError('Password and Confirm Password do not match.');
      return;
    }
    setSubmitting(true);
    try {
      const data = await apiRequest<{ token?: string; user?: User }>('/api/auth/register', {
        method: 'POST',
        body: JSON.stringify({
          fullName,
          dob,
          gender,
          mobile,
          email,
          password,
          address,
          city,
          state,
          pinCode,
          accountType,
          bloodGroup,
          availabilityStatus,
          lastDonationDate: lastDonationDate || null,
          hospitalName,
          patientName,
          unitsRequired,
          requiredDate,
          department,
          designation,
        }),
      });
      if (data.token && data.user) {
        setStoredToken(data.token);
        onRegistered(email, accountType, data.user);
      } else {
        onRegistered(email, accountType);
      }
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="min-h-screen pink-wave-bg py-6 px-4">
      <div className="max-w-4xl mx-auto">
        <div className="flex flex-wrap items-center justify-between gap-3 mb-4">
          <div className="flex items-center gap-2.5">
            <BrandMark size={34} />
            <h1 className="text-[20px] sm:text-[22px] font-bold text-[#141416]">Create Your Account</h1>
          </div>
          <button
            type="button"
            onClick={onOpenLogin}
            className="text-sm font-semibold text-[#C8102E] hover:underline cursor-pointer"
          >
            Already have an account? Sign In
          </button>
        </div>

        <form
          onSubmit={handleSubmit}
          className="bg-white rounded-3xl border border-[#F1D4D8] shadow-md p-6 sm:p-8 space-y-5"
        >
          <h2 className="text-base font-bold text-[#B80016]">Personal &amp; Account Information</h2>

          {error && (
            <div className="p-3 rounded-xl bg-[#FFF0F2] border border-[#F1D4D8] text-xs font-semibold text-[#B80016]">
              {error}
            </div>
          )}

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <Field label="Full Name *">
              <input value={fullName} onChange={(e) => setFullName(e.target.value)} placeholder="Full Name" className={inputCls} required />
            </Field>
            <Field label="Account Type *">
              <select value={accountType} onChange={(e) => setAccountType(e.target.value)} className={inputCls}>
                <option value="Donor">Donor</option>
                <option value="Blood Seeker">Blood Seeker</option>
                <option value="Admin">Admin</option>
              </select>
            </Field>
            <Field label="Date of Birth * (YYYY-MM-DD)">
              <input type="date" value={dob} onChange={(e) => setDob(e.target.value)} className={inputCls} required />
            </Field>
            <Field label="Gender *">
              <select value={gender} onChange={(e) => setGender(e.target.value)} className={inputCls}>
                <option value="Female">Female</option>
                <option value="Male">Male</option>
                <option value="Other">Other</option>
              </select>
            </Field>
            <Field label="Mobile Number *">
              <input value={mobile} onChange={(e) => setMobile(e.target.value)} placeholder="10-digit mobile number" className={inputCls} required />
            </Field>
            <Field label="Email Address *">
              <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} placeholder="you@example.com" className={inputCls} required />
            </Field>
            <Field label="Password * (min 6 chars)">
              <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} className={inputCls} required />
            </Field>
            <Field label="Confirm Password *">
              <input type="password" value={confirmPassword} onChange={(e) => setConfirmPassword(e.target.value)} className={inputCls} required />
            </Field>
            <Field label="Address *">
              <input value={address} onChange={(e) => setAddress(e.target.value)} placeholder="Street / Area" className={inputCls} required />
            </Field>
            <Field label="City *">
              <input value={city} onChange={(e) => setCity(e.target.value)} placeholder="City" className={inputCls} required />
            </Field>
            <Field label="State *">
              <input value={state} onChange={(e) => setState(e.target.value)} placeholder="State" className={inputCls} required />
            </Field>
            <Field label="PIN Code *">
              <input value={pinCode} onChange={(e) => setPinCode(e.target.value)} placeholder="e.g. 560001" className={inputCls} required />
            </Field>
          </div>

          {/* Role Specific Section */}
          <div className="rounded-2xl bg-[#FFF5F6] border border-[#F1D4D8] p-5 space-y-4">
            {accountType === 'Donor' && (
              <>
                <h3 className="text-sm font-bold text-[#B80016]">Donor Specific Details</h3>
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  <Field label="Blood Group *">
                    <select value={bloodGroup} onChange={(e) => setBloodGroup(e.target.value as BloodGroup)} className={inputCls}>
                      {BLOOD_GROUPS.map((bg) => <option key={bg} value={bg}>{bg}</option>)}
                    </select>
                  </Field>
                  <Field label="Availability Status *">
                    <select value={availabilityStatus} onChange={(e) => setAvailabilityStatus(e.target.value)} className={inputCls}>
                      <option value="Available to Donate">Available to Donate</option>
                      <option value="Unavailable">Unavailable</option>
                    </select>
                  </Field>
                  <Field label="Last Donation Date (optional)">
                    <input type="date" value={lastDonationDate} onChange={(e) => setLastDonationDate(e.target.value)} className={inputCls} />
                  </Field>
                </div>
              </>
            )}

            {accountType === 'Blood Seeker' && (
              <>
                <h3 className="text-sm font-bold text-[#B80016]">Blood Seeker Specific Details</h3>
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  <Field label="Blood Group Required *">
                    <select value={bloodGroup} onChange={(e) => setBloodGroup(e.target.value as BloodGroup)} className={inputCls}>
                      {BLOOD_GROUPS.map((bg) => <option key={bg} value={bg}>{bg}</option>)}
                    </select>
                  </Field>
                  <Field label="Hospital Name *">
                    <input value={hospitalName} onChange={(e) => setHospitalName(e.target.value)} placeholder="Hospital Name" className={inputCls} required />
                  </Field>
                  <Field label="Patient Name *">
                    <input value={patientName} onChange={(e) => setPatientName(e.target.value)} placeholder="Patient Name" className={inputCls} required />
                  </Field>
                  <Field label="Units Required *">
                    <input type="number" min={1} max={20} value={unitsRequired} onChange={(e) => setUnitsRequired(Number(e.target.value))} className={inputCls} required />
                  </Field>
                  <Field label="Required Date *">
                    <input type="date" value={requiredDate} onChange={(e) => setRequiredDate(e.target.value)} className={inputCls} required />
                  </Field>
                </div>
              </>
            )}

            {accountType === 'Admin' && (
              <>
                <h3 className="text-sm font-bold text-[#B80016]">Administrator Details</h3>
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  <Field label="Department *">
                    <input value={department} onChange={(e) => setDepartment(e.target.value)} className={inputCls} required />
                  </Field>
                  <Field label="Designation *">
                    <input value={designation} onChange={(e) => setDesignation(e.target.value)} className={inputCls} required />
                  </Field>
                </div>
              </>
            )}
          </div>

          <div className="flex justify-end gap-3 pt-2">
            <button
              type="button"
              onClick={onBackWelcome}
              className="px-5 h-11 rounded-xl border border-[#EAEAEE] text-sm font-bold text-[#191919] hover:bg-[#F9FAFB] cursor-pointer"
            >
              Back to Welcome
            </button>
            <button
              type="submit"
              disabled={submitting}
              className="px-6 h-11 rounded-xl bg-[#E50920] hover:bg-[#CC081C] disabled:opacity-60 text-white text-sm font-bold shadow-sm cursor-pointer"
            >
              {submitting ? 'Creating...' : 'Create Account'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

const inputCls =
  'w-full h-10 px-3 rounded-xl border border-[#EAEAEE] bg-white focus:border-[#E50920] focus:outline-none text-sm';

const Field: React.FC<{ label: string; children: React.ReactNode }> = ({ label, children }) => (
  <div>
    <label className="block text-xs font-bold text-[#191919] mb-1">{label}</label>
    {children}
  </div>
);
