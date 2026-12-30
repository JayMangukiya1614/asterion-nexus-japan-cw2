/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,ts,jsx,tsx}'],
  theme: {
    extend: {
      colors: {
        indigoJp: '#1B2A4A',
        crimsonJp: '#BC002D',
        washi: '#F8F7F4'
      }
    }
  },
  plugins: []
};
