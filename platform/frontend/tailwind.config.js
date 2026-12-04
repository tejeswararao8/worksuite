/** @type {import('tailwindcss').Config} */
module.exports = {
  content: ['./src/**/*.{js,jsx,ts,tsx}'],
  theme: {
    extend: {
      fontFamily: {
        sans: ['Inter', '-apple-system', 'BlinkMacSystemFont', 'Segoe UI', 'Roboto', 'sans-serif'],
      },
      colors: {
        // Application surfaces and text
        canvas: '#F5F7FC',
        ink: '#172033',
        line: '#E5EAF2',
        // Brand accents
        brand: { primary: '#4F46E5', blue: '#2563EB', violet: '#7C3AED', cyan: '#06B6D4' },
        // Sidebar surface tokens
        nav: {
          bg: '#111827',
          surface: '#18243B',
          raised: '#18243B',
          line: 'rgba(255, 255, 255, 0.07)',
          hover: '#253451',
          active: '#3449A8',
          text: '#A9B6D3',
          strong: '#F1F5FF',
          muted: '#6B7A99',
          accent: '#8B9CFF',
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