import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';
import LanguageDetector from 'i18next-browser-languagedetector';

import enTranslation from './locales/en/translation.json';
import arTranslation from './locales/ar/translation.json';
import hiTranslation from './locales/hi/translation.json';
// Public website copy lives in its own file per language and is merged under the landing key.
import enLanding from './locales/en/landing.json';
import arLanding from './locales/ar/landing.json';
import hiLanding from './locales/hi/landing.json';
// Authenticated app shell + dashboard copy, merged under the shell key.
import enShell from './locales/en/shell.json';
import arShell from './locales/ar/shell.json';
import hiShell from './locales/hi/shell.json';
// My Workspace (profile, attendance, leave, personal dashboard) copy, merged under the workspace key.
import enWorkspace from './locales/en/workspace.json';
import arWorkspace from './locales/ar/workspace.json';
import hiWorkspace from './locales/hi/workspace.json';

export const SUPPORTED_LANGUAGES = [
  { code: 'en', label: 'English', dir: 'ltr' },
  { code: 'ar', label: 'العربية', dir: 'rtl' },
  { code: 'hi', label: 'हिंदी',   dir: 'ltr' },
];

export const RTL_LANGUAGES = ['ar'];

i18n
  .use(LanguageDetector)
  .use(initReactI18next)
  .init({
    resources: {
      en: { translation: { ...enTranslation, landing: enLanding, shell: enShell, workspace: enWorkspace } },
      ar: { translation: { ...arTranslation, landing: arLanding, shell: arShell, workspace: arWorkspace } },
      hi: { translation: { ...hiTranslation, landing: hiLanding, shell: hiShell, workspace: hiWorkspace } },
    },
    fallbackLng: 'en',
    interpolation: { escapeValue: false },
    detection: {
      order: ['localStorage', 'navigator'],
      caches: ['localStorage'],
    },
  });

/** Apply RTL/LTR direction to the document root. */
export function applyLanguageDirection(lang) {
  const isRtl = RTL_LANGUAGES.includes(lang);
  document.documentElement.dir = isRtl ? 'rtl' : 'ltr';
  document.documentElement.lang = lang;
}

export default i18n;
