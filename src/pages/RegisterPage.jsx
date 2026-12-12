import React, { useEffect, useState } from 'react';
import { Eye, EyeOff, AlertCircle, CheckCircle2 } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useLanguage } from '../context/LanguageContext';
import LanguageToggle from '../components/LanguageToggle';
import { BrandMark } from '../components/BrandArt';
import paddyPhoto from '../assets/myanmar-paddy.jpg';
import { normalizeMyanmarPhone } from '../utils/phone';

function RegisterForm({ onNavigate }) {
  const [phone, setPhone] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const { register, isAuthenticated } = useAuth();
  const { t } = useLanguage();

  useEffect(() => {
    if (isAuthenticated) onNavigate('dashboard');
  }, [isAuthenticated, onNavigate]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    const normalized = normalizeMyanmarPhone(phone.trim());
    if (normalized.error) {
      setError(normalized.error);
      return;
    }
    const trimmedEmail = email.trim();
    if (trimmedEmail && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(trimmedEmail)) {
      setError('Enter a valid email address, or leave it blank.');
      return;
    }
    setSubmitting(true);
    try {
      await register({ phone: normalized.value, email: trimmedEmail || null, password });
      setSuccess(t.auth.accountCreated);
      onNavigate('login');
    } catch (err) {
      setError(err.message || 'Registration failed. Please try again.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <form
      onSubmit={handleSubmit}
      className="surface-card p-6 sm:p-8 space-y-5 w-full"
      aria-labelledby="register-heading"
    >
      <h1 id="register-heading" className="text-2xl font-bold text-[#17231b]">
        {t.auth.createAccountTitle}
      </h1>

      {error && (
        <div
          role="alert"
          className="flex items-start gap-2.5 rounded-xl border border-[#f4c7c7] bg-[#fef4f4] px-3.5 py-3 text-sm text-[#8d1c1c]"
        >
          <AlertCircle size={17} className="mt-0.5 shrink-0" aria-hidden="true" />
          <span>{error}</span>
        </div>
      )}

      {success && (
        <div
          role="status"
          className="flex items-start gap-2.5 rounded-xl border border-[#cde2d2] bg-[#eff7f1] px-3.5 py-3 text-sm text-[#184c32]"
        >
          <CheckCircle2 size={17} className="mt-0.5 shrink-0" aria-hidden="true" />
          <span>{success}</span>
        </div>
      )}

      <div className="space-y-4">
        <div>
          <label htmlFor="reg-phone" className="block text-sm font-semibold text-[#17231b] mb-1.5">
            {t.auth.phoneLabel}
          </label>
          <input
            id="reg-phone"
            name="phone"
            type="tel"
            inputMode="tel"
            autoComplete="tel"
            autocorrect="off"
            autocapitalize="none"
            spellcheck="false"
            enterkeyhint="next"
            value={phone}
            onChange={(e) => setPhone(e.target.value)}
            required
            className="input-field"
            placeholder="09 123 456 789"
          />
          <p className="mt-1.5 text-sm leading-relaxed text-[#515e54]">{t.auth.phoneRegisterHint}</p>
        </div>

        <div>
          <label htmlFor="reg-email" className="block text-sm font-semibold text-[#17231b] mb-1.5">
            {t.auth.emailOptional}
          </label>
          <input
            id="reg-email"
            name="email"
            type="email"
            autoComplete="email"
            autocorrect="off"
            autocapitalize="none"
            spellcheck="false"
            enterkeyhint="next"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            className="input-field"
            placeholder="farmer@example.com"
          />
        </div>

        <div>
          <label htmlFor="reg-password" className="block text-sm font-semibold text-[#17231b] mb-1.5">
            {t.auth.passwordLabel}
          </label>
          <div className="relative">
            <input
              id="reg-password"
              name="password"
              type={showPassword ? 'text' : 'password'}
              autoComplete="new-password"
              enterkeyhint="done"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
              minLength={8}
              className="input-field pr-12"
              placeholder="••••••••"
            />
            <button
              type="button"
              onClick={() => setShowPassword((prev) => !prev)}
              aria-pressed={showPassword}
              aria-label={showPassword ? t.auth.hidePassword : t.auth.showPassword}
              className="absolute right-1.5 top-1/2 -translate-y-1/2 flex h-9 w-9 items-center justify-center rounded-lg text-[#515e54] hover:bg-[#f1efe8] hover:text-[#17231b] cursor-pointer"
            >
              {showPassword ? <EyeOff size={18} aria-hidden="true" /> : <Eye size={18} aria-hidden="true" />}
            </button>
          </div>
          <p className="mt-1.5 text-sm leading-relaxed text-[#515e54]">{t.auth.passwordMinHint}</p>
        </div>
      </div>

      <button type="submit" disabled={submitting} className="btn-primary w-full min-h-14 text-lg">
        {submitting ? t.auth.creatingAccount : t.auth.createAccountBtn}
      </button>

      <p className="text-center text-sm text-[#515e54] pt-3 border-t border-[#ece9df]">
        {t.auth.haveAccount}{' '}
        <button
          type="button"
          className="font-semibold text-[#1b4d38] underline underline-offset-4 hover:text-[#143b2b] cursor-pointer py-1 px-1"
          onClick={() => onNavigate('login')}
        >
          {t.auth.signInLink}
        </button>
      </p>
    </form>
  );
}

export default function RegisterPage({ onNavigate }) {
  const { t } = useLanguage();

  return (
    <div className="min-h-dvh grid lg:grid-cols-[1.05fr_1fr] bg-[#f7f6f2]">
      <aside className="hidden lg:block relative overflow-hidden bg-[#163f2e] text-white">
        <img
          src={paddyPhoto}
          alt="Myanmar farmers planting rice seedlings in a paddy field"
          className="absolute inset-0 h-full w-full object-cover object-center"
        />
        <div
          className="absolute inset-0 bg-gradient-to-t from-[#0d261b]/85 via-[#0d261b]/15 to-[#0d261b]/60"
          aria-hidden="true"
        />
        <div className="relative z-10 flex h-full flex-col justify-between p-10 xl:p-12">
          <div className="flex items-center gap-3">
            <BrandMark variant="light" className="h-10 w-10 shadow-sm" />
            <div>
              <p className="text-lg font-bold tracking-tight text-white">{t.brandName}</p>
              <p className="text-xs text-[#e2efe6]">{t.brandSub}</p>
            </div>
          </div>

          <p className="text-xl xl:text-2xl font-bold leading-snug text-white max-w-md">
            {t.brandTagline}
          </p>
        </div>
      </aside>

      <main className="flex flex-col justify-between p-4 sm:p-8 lg:p-12">
        <div className="flex items-center justify-between gap-3 max-w-md w-full mx-auto">
          <div className="flex items-center gap-2.5 lg:invisible">
            <BrandMark className="h-8 w-8" />
            <span className="text-sm font-bold text-[#17231b]">{t.brandName}</span>
          </div>
          <LanguageToggle />
        </div>

        <div className="max-w-md w-full mx-auto my-auto py-5 space-y-4">
          <div className="lg:hidden overflow-hidden rounded-2xl border border-[#e4e1d8] aspect-[16/9]">
            <img
              src={paddyPhoto}
              alt="Myanmar farmers working in a rice paddy field"
              className="h-full w-full object-cover"
            />
          </div>
          <RegisterForm onNavigate={onNavigate} />
        </div>

        <div aria-hidden="true" />
      </main>
    </div>
  );
}
