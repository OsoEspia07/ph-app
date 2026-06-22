/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        'prados-emerald': '#2D5A4A',
        'prados-teal': '#4ECDC4', 
        'prados-lime': '#A8C686',
        'prados-dark': '#1A1A1A',
        'prados-gray': '#8A8A8A'
      },
      fontFamily: {
        'elegant': ['Playfair Display', 'serif'],
        'sans': ['Inter', 'sans-serif']
      }
    }
  },
  plugins: [],
}
