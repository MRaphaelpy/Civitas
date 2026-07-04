import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import tailwindcss from '@tailwindcss/vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    react(),
    tailwindcss(),
  ],
  server: {
    allowedHosts: [
      '16a5-2804-2bc-1cf-af00-141a-a9b8-a356-3fd8.ngrok-free.app',
      'localhost',
    ],
  },
})
