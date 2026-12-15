import { useNavigate } from 'react-router-dom'
import SignIn from '../signin/signin'
import { findProfileByEmail, createUserProfile, isVendorOnboarded } from '../../onboarding/onboardingApi'
import { registerUser, authenticateUser } from '../../../API/authApi'

export default function AuthApp({ initialMode = "signin" }) {
  const navigate = useNavigate()

  const completeSignIn = (authenticatedUser, cleanEmail) => {
    const cleanUsername = authenticatedUser.username || cleanEmail.split('@')[0] || 'vendor'

    sessionStorage.setItem('cityspaceVendorAuthenticated', 'true')
    sessionStorage.setItem('cityspaceVendorName', cleanUsername)
    sessionStorage.setItem('cityspaceVendorEmail', cleanEmail)
    localStorage.setItem('cityspaceVendorAuthenticated', 'true')
    localStorage.setItem('cityspaceVendorName', cleanUsername)
    localStorage.setItem('cityspaceVendorEmail', cleanEmail)

    const existingProfile = findProfileByEmail(cleanEmail)
    const resolvedVendorId =
      authenticatedUser.vendorId ||
      authenticatedUser.id ||
      existingProfile?.createProfile?.vendorId ||
      existingProfile?.id ||
      cleanUsername
    const memberId = resolvedVendorId
    const profileData = existingProfile?.createProfile || {}
    const signupProfile = {
      vendorId: resolvedVendorId,
      email: profileData.email || cleanEmail,
      firstName: profileData.firstName || cleanUsername,
      lastName: profileData.lastName || '',
    }
    sessionStorage.setItem('cityspaceVendorId', resolvedVendorId)
    sessionStorage.setItem('memberProfileId', resolvedVendorId)
    sessionStorage.setItem('signupProfile', JSON.stringify(signupProfile))
    localStorage.setItem('cityspaceVendorId', resolvedVendorId)
    localStorage.setItem('memberProfileId', resolvedVendorId)
    localStorage.setItem('signupProfile', JSON.stringify(signupProfile))

    if (!existingProfile) {
      createUserProfile({
        id: memberId,
        createProfile: {
          firstName: cleanUsername,
          lastName: '',
          email: cleanEmail,
          emailVerified: true,
          vendorId: resolvedVendorId,
        },
      })
    }

    if (!isVendorOnboarded(cleanEmail)) {
      navigate('/vendor/vendor-onboarding/kyc-details', {
        replace: true,
        state: { memberId, signupProfile },
      })
      return
    }

    navigate('/vendor/dashboard', {
      replace: true,
      state: {
        memberId,
        profile: {
          firstName: signupProfile.firstName,
          lastName: signupProfile.lastName,
          email: signupProfile.email,
          phone: profileData.phone || '',
        },
      },
    })
  }

  const handleSignIn = async ({ email, password }) => {
    const cleanEmail = (email || '').trim().toLowerCase()
    
    // Verify credentials
    let authenticatedUser
    try {
      authenticatedUser = await authenticateUser({ email: cleanEmail, password })
    } catch (err) {
      if (err.message && err.message.toLowerCase().includes('verify your email')) {
        const storedVid =
          sessionStorage.getItem('vendorVerificationId') ||
          localStorage.getItem('vendorVerificationId') ||
          ''
        return {
          needOtp: true,
          email: cleanEmail,
          username: cleanEmail.split('@')[0],
          verificationId: storedVid,
        }
      }
      throw err
    }

    if (authenticatedUser.requiresOtp) {
      return {
        needOtp: true,
        loginOtp: true,
        email: authenticatedUser.email || cleanEmail,
        username: authenticatedUser.username,
        verificationId: authenticatedUser.verificationId,
        emailSent: authenticatedUser.emailSent,
        resendAvailableAt: authenticatedUser.resendAvailableAt,
        message: authenticatedUser.message,
      }
    }

    completeSignIn(authenticatedUser, cleanEmail)
  }

  const handleSignUp = async ({
    username,
    email,
    password,
    confirmPassword,
    mobileNumber = '',
    countryCode = '+91',
  }) => {
    const cleanEmail = (email || '').trim().toLowerCase()
    const cleanUsername = (username || cleanEmail.split('@')[0] || 'vendor').trim()

    const account = await registerUser({
      username: cleanUsername,
      email: cleanEmail,
      password,
      confirmPassword: confirmPassword || password,
      mobileNumber,
      countryCode,
    })
    const memberId = account.id

    // Create onboarding profile
    createUserProfile({
      id: memberId,
      createProfile: {
        firstName: cleanUsername,
        lastName: '',
        email: cleanEmail,
        phone: mobileNumber ? `${countryCode} ${mobileNumber}` : '',
        emailVerified: false,
        vendorId: cleanUsername,
      },
    })

    const signupProfile = {
      vendorId: account.username,
      email: account.email,
      firstName: account.username,
      lastName: '',
    }

    sessionStorage.setItem('cityspaceVendorAuthenticated', 'true')
    sessionStorage.setItem('cityspaceVendorName', account.username)
    sessionStorage.setItem('cityspaceVendorEmail', account.email)
    sessionStorage.setItem('memberProfileId', memberId)
    sessionStorage.setItem('signupProfile', JSON.stringify(signupProfile))
    sessionStorage.removeItem('cityspaceVendorOnboarded')

    localStorage.setItem('cityspaceVendorAuthenticated', 'true')
    localStorage.setItem('cityspaceVendorName', account.username)
    localStorage.setItem('cityspaceVendorEmail', account.email)
    localStorage.setItem('memberProfileId', memberId)
    localStorage.setItem('signupProfile', JSON.stringify(signupProfile))

    if (account.verificationId) {
      sessionStorage.setItem('vendorVerificationId', account.verificationId)
      localStorage.setItem('vendorVerificationId', account.verificationId)
    }

    // Keep the user in the same Sprout card to enter the OTP
    return {
      needOtp: true,
      username: account.username || cleanUsername,
      email: account.email || cleanEmail,
      verificationId: account.verificationId,
      emailSent: account.emailSent,
      message: account.message,
      memberId,
      signupProfile,
    }
  }

  const handleOtpSuccess = (data) => {
    if (data?.loginOtp) {
      completeSignIn(data, (data.email || '').trim().toLowerCase())
      return
    }

    const memberId =
      data?.memberId ||
      sessionStorage.getItem('memberProfileId') ||
      ('mem_' + Date.now().toString(36))
    const signupProfile =
      data?.signupProfile ||
      (() => {
        try {
          return JSON.parse(sessionStorage.getItem('signupProfile') || '{}')
        } catch {
          return {}
        }
      })()

    sessionStorage.setItem('cityspaceVendorAuthenticated', 'true')
    localStorage.setItem('cityspaceVendorAuthenticated', 'true')

    navigate('/vendor/vendor-onboarding/kyc-details', {
      replace: true,
      state: { memberId, signupProfile },
    })
  }

  const handleGoogleSuccess = async (googleData) => {
    const cleanEmail = (googleData.email || '').trim().toLowerCase()
    const cleanUsername = googleData.username || cleanEmail.split('@')[0] || 'vendor'
    const memberId = googleData.vendorId || googleData.id || ('mem_' + Date.now().toString(36))

    const signupProfile = {
      vendorId: googleData.vendorId || cleanUsername,
      email: cleanEmail,
      firstName: cleanUsername,
      lastName: '',
    }

    sessionStorage.setItem('cityspaceVendorAuthenticated', 'true')
    sessionStorage.setItem('cityspaceVendorName', cleanUsername)
    sessionStorage.setItem('cityspaceVendorEmail', cleanEmail)
    sessionStorage.setItem('memberProfileId', memberId)
    sessionStorage.setItem('signupProfile', JSON.stringify(signupProfile))

    localStorage.setItem('cityspaceVendorAuthenticated', 'true')
    localStorage.setItem('cityspaceVendorName', cleanUsername)
    localStorage.setItem('cityspaceVendorEmail', cleanEmail)
    localStorage.setItem('memberProfileId', memberId)
    localStorage.setItem('signupProfile', JSON.stringify(signupProfile))

    createUserProfile({
      id: memberId,
      createProfile: {
        firstName: cleanUsername,
        lastName: '',
        email: cleanEmail,
        emailVerified: true,
        vendorId: cleanUsername,
      },
    })

    if (!googleData.onboarded && !isVendorOnboarded(cleanEmail)) {
      navigate('/vendor/vendor-onboarding/kyc-details', {
        replace: true,
        state: { memberId, signupProfile },
      })
      return
    }

    navigate('/vendor/dashboard', {
      replace: true,
      state: {
        memberId,
        profile: {
          firstName: signupProfile.firstName,
          lastName: signupProfile.lastName,
          email: signupProfile.email,
          phone: '',
        },
      },
    })
  }

  return (
    <SignIn
      initialMode={initialMode}
      onContinue={handleSignIn}
      onSignUp={handleSignUp}
      onGoogleSuccess={handleGoogleSuccess}
      onOtpSuccess={handleOtpSuccess}
    />
  )
}
