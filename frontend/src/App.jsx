import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import AuthApp from './Components/Auth/AuthApp/AuthApp'
import SignupOTP from './Components/Auth/SignupOTP/signupOTP'
import OnboardingApp from './Components/onboarding/OnboardingApp'
import VendorCategoryDashboard from './Components/DashBoard/VendorCategoryDashboard/VendorCategoryDashboard'
import ProfileStep from './Components/registration/ProfileStep'

function AuthGuard({ children }) {
  const isAuthenticated = (() => {
    try {
      return (
        sessionStorage.getItem('cityspaceVendorAuthenticated') === 'true' ||
        localStorage.getItem('cityspaceVendorAuthenticated') === 'true'
      );
    } catch {
      return false;
    }
  })();
  if (!isAuthenticated) return <Navigate to="/signin" replace />;
  return children;
}

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Navigate to="/signin" replace />} />
        <Route path="/signin/*" element={<AuthApp initialMode="signin" />} />
        <Route path="/signup" element={<AuthApp initialMode="signup" />} />
        <Route path="/verify-otp" element={<AuthApp initialMode="otp" />} />
        <Route path="/vendor-onboarding/*" element={<OnboardingApp />} />
        <Route path="/registration" element={<ProfileStep />} />
        <Route path="/modules" element={<Navigate to="/dashboard/dining" replace />} />
        <Route path="/dashboard/*" element={<AuthGuard><VendorCategoryDashboard /></AuthGuard>} />
        <Route path="/vendor/signin/*" element={<AuthApp initialMode="signin" />} />
        <Route path="/vendor/signup" element={<AuthApp initialMode="signup" />} />
        <Route path="/vendor/verify-otp" element={<AuthApp initialMode="otp" />} />
        <Route path="/vendor/vendor-onboarding/*" element={<OnboardingApp />} />
        <Route path="/vendor/registration" element={<ProfileStep />} />
        <Route path="/vendor/dashboard/*" element={<AuthGuard><VendorCategoryDashboard /></AuthGuard>} />
        <Route path="*" element={<Navigate to="/signin" replace />} />
      </Routes>
    </BrowserRouter>
  )
}

export default App
