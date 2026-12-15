import { useNavigate } from 'react-router-dom'

const AccountType = ({ accountType, setAccountType }) => {
  const navigate = useNavigate()

  return (
    <div className="account-type">

      <button
        type="button"
        className={accountType === "vendor" ? "active" : ""}
        onClick={() => setAccountType("vendor")}
      >
        I’m vendor
      </button>

      <button
        type="button"
        className={accountType === "user" ? "active" : ""}
        onClick={() => {
          setAccountType("user");
          navigate("/vendor/signup");
        }}
      >
        I’m user
      </button>

    </div>
  );
};
  
export default AccountType;