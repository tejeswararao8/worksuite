/** @type {import('tailwindcss').Config} */
module.exports = {
  content: ['./src/**/*.{js,jsx,ts,tsx}'],
  theme: {
    extend: {
      fontFamily: {
        sans: ['Inter', '-apple-system', 'BlinkMacSystemFont', 'Segoe UI', 'Roboto', 'sans-serif'],
      },
      colors: {
        canvas: '#f8fafc',
        // Navigation surface tokens (sidebar + drawer).
        nav: {
          bg: '#0e1729',
          raised: '#16213a',
          line: 'rgba(255, 255, 255, 0.06)',
          hover: 'rgba(255, 255, 255, 0.05)',
          active: 'rgba(129, 140, 248, 0.15)',
          text: '#9aa8c0',
          strong: '#eef2fb',
          muted: '#5d6b86',
          accent: '#818cf8',
        },
      },
      // Layout dimensions are CSS variables (see index.css) so JS-free CSS and Tailwind share one source.
      width: { sidebar: 'var(--nav-w)', 'sidebar-collapsed': 'var(--nav-w-collapsed)' },
      height: { topbar: 'var(--topbar-h)' },
      zIndex: { topbar: '30', drawer: '45', sidebar: '50', popover: '60', modal: '70' },
      transitionDuration: { nav: '260ms' },
      transitionTimingFunction: { nav: 'cubic-bezier(0.22, 1, 0.36, 1)' },
      boxShadow: {
        card: '0 1px 2px rgba(15, 23, 42, 0.04), 0 1px 3px rgba(15, 23, 42, 0.06)',
        'card-hover': '0 4px 14px rgba(15, 23, 42, 0.08)',
        popover: '0 18px 48px -12px rgba(15, 23, 42, 0.28), 0 2px 8px rgba(15, 23, 42, 0.08)',
      },
      keyframes: {
        pop: { from: { opacity: '0', transform: 'translateY(6px) scale(0.98)' }, to: { opacity: '1', transform: 'none' } },
        rise: { from: { opacity: '0', transform: 'translateY(10px)' }, to: { opacity: '1', transform: 'none' } },
        slideIn: { from: { opacity: '0', transform: 'translateX(-4px)' }, to: { opacity: '1', transform: 'none' } },
      },
      animation: {
        pop: 'pop 160ms cubic-bezier(0.22, 1, 0.36, 1)',
        rise: 'rise 420ms cubic-bezier(0.22, 1, 0.36, 1) both',
        'slide-in': 'slideIn 140ms cubic-bezier(0.22, 1, 0.36, 1)',
      },
    },
  },
  plugins: [],
}