
function Login() {

  const handleGoogleLogin = () => {
    window.location.href = "http://localhost:8080/auth/linkedin/login";
  };

  return (
    <div style={{ textAlign: "center", marginTop: "100px" }}>
      <h2>OAuth Practice</h2>

      <button onClick={handleGoogleLogin}>
        Login with LinkedIn
      </button>
    </div>
  );
}

export default Login;