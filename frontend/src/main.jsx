
import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { GoogleOAuthProvider } from '@react-oauth/google'

import './index.css'
import App from './App.jsx'

const googleClientId =
  import.meta.env.VITE_GOOGLE_CLIENT_ID ||
  '436813139322-7305f7pj7frdbtl3f6tl96bn2aeu97ak.apps.googleusercontent.com'

// Prevent mouse wheel from accidentally incrementing/decrementing number inputs
if (typeof window !== 'undefined') {
  window.addEventListener(
    'wheel',
    (event) => {
      if (
        (document.activeElement && document.activeElement.tagName === 'INPUT' && document.activeElement.type === 'number') ||
        (event.target && event.target.tagName === 'INPUT' && event.target.type === 'number')
      ) {
        if (document.activeElement && document.activeElement.type === 'number') {
          document.activeElement.blur();
        }
      }
    },
    { passive: true }
  );
}

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <GoogleOAuthProvider clientId={googleClientId}>
      <App />
    </GoogleOAuthProvider>
  </StrictMode>,
)
