/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      fontFamily: {
        sans: ['"Plus Jakarta Sans"', 'Inter', 'system-ui', 'sans-serif'],
        mono: ['"JetBrains Mono"', 'ui-monospace', 'SFMono-Regular', 'monospace'],
      },
      colors: {
        mocha: {
          50: '#FCF8F4',
          100: '#F5EAE0',
          200: '#E8D5C4',
          300: '#D4B69C',
          400: '#BC926E',
          500: '#9F6B43',
          600: '#8A5732',
          700: '#724424',
          800: '#5A341B',
          900: '#3D2314',
          950: '#2A180D',
        },
      },
    },
  },
  plugins: [],
};
