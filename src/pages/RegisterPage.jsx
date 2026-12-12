import React, { useEffect, useState } from 'react';
import { Eye, EyeOff, AlertCircle, CheckCircle2 } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useLanguage } from '../context/LanguageContext';
import LanguageToggle from '../components/LanguageToggle';
import { BrandMark, RiceTerraceIllustration } from '../components/BrandArt';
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
      className="surface-card p-6 sm:p-8 space-y-6 w-full"
      aria-labelledby="register-heading"
    >
      <div>
        <h1 id="register-heading" className="text-2xl font-bold text-[#17231b]">
          {t.auth.createAccountTitle}
        </h1>
        <p className="mt-1.5 text-sm text-[#515e54] leading-relaxed">
          {t.auth.createAccountHint}
        </p>
      </div>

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
          <label htmlFor="reg-phone" className="block text-sm font-semibold text-[#17231b] mb-1">
            {t.auth.phoneLabel}
          </label>
          <p id="reg-phone-hint" className="text-xs text-[#657268] mb-2">
            {t.auth.phoneRegisterHint}
          </p>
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
            aria-describedby="reg-phone-hint"
            value={phone}
            onChange={(e) => setPhone(e.target.value)}
            required
            className="input-field"
            placeholder="09 123 456 789"
          />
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
          <label htmlFor="reg-password" className="block text-sm font-semibold text-[#17231b] mb-1">
            {t.auth.passwordLabel}
          </label>
          <p id="reg-pass-hint" className="text-xs text-[#657268] mb-2">
            {t.auth.passwordMinHint}
          </p>
          <div className="relative">
            <input
              id="reg-password"
              name="password"
              type={showPassword ? 'text' : 'password'}
              autoComplete="new-password"
              enterkeyhint="done"
              aria-describedby="reg-pass-hint"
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
        </div>
      </div>

      <button type="submit" disabled={submitting} className="btn-primary w-full">
        {submitting ? t.auth.creatingAccount : t.auth.createAccountBtn}
      </button>

      <p className="text-center text-sm text-[#515e54] pt-2 border-t border-[#ece9df]">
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
    <div className="min-h-dvh grid lg:grid-cols-[1fr_1.05fr] bg-[#f7f6f2]">
      <aside className="hidden lg:flex flex-col justify-between bg-[#163f2e] text-white overflow-hidden">
        <div className="p-10 xl:p-12 space-y-8">
          <div className="flex items-center gap-3">
            <BrandMark variant="light" className="h-10 w-10" />
            <div>
              <p className="text-lg font-bold tracking-tight">{t.brandName}</p>
              <p className="text-xs text-[#bdd2c5]">{t.brandSub}</p>
            </div>
          </div>

          <div className="max-w-md space-y-4 pt-6">
            <h2 className="text-3xl font-bold leading-snug text-white">
              {t.brandTagline}
            </h2>
            <p className="text-sm text-[#cde0d4] leading-relaxed">
              {t.auth.createAccountHint}
            </p>
          </div>
        </div>

        <div className="w-full pt-4">
          <RiceTerraceIllustration className="w-full h-auto block" />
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

        <div className="max-w-md w-full mx-auto my-auto py-6">
          <RegisterForm onNavigate={onNavigate} />
        </div>

        <p className="text-center text-xs text-[#657268] max-w-md mx-auto">
          {t.auth.simpleTrustBadge}
        </p>
      </main>
    </div>
  );
}
