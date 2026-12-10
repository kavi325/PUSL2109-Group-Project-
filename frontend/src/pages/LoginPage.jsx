import { useState } from "react";
import { useNavigate } from "react-router-dom";

export default function LoginPage() {
    const navigate = useNavigate();
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");

    const handleLogin = () => {
        if (!email || !password) {
            alert("Email and Password danna!");
            return;
        }
        localStorage.setItem("userEmail", email);
        navigate("/devices");
    };

    const input = { width: "100%", padding: "13px 14px", borderRadius: 10, border: "1px solid #334155", background: "#0f172a", color: "white", marginBottom: 14, fontSize: 14, boxSizing: "border-box", outline: "none" };
    const label = { fontSize: 12, fontWeight: 700, color: "#94a3b8", display: "block", marginBottom: 6, letterSpacing: 0.5, textTransform: "uppercase" };

    return (
        <div style={{ minHeight: "100vh", background: "#0b1120", display: "flex", justifyContent: "center", alignItems: "center", padding: 20, fontFamily: "sans-serif" }}>
            <div style={{ background: "#1e293b", width: "100%", maxWidth: 400, padding: 32, borderRadius: 16, border: "1px solid #334155", boxShadow: "0 20px 50px rgba(0,0,0,0.5)" }}>
                <h1 style={{ margin: "0 0 5px", color: "white", textAlign: "center" }}>Welcome Back</h1>
                <p style={{ color: "#94a3b8", textAlign: "center", marginTop: 0, marginBottom: 25, fontSize: 14 }}>Login to manage your devices</p>

                <label style={label}>Email</label>
                <input placeholder="Enter your email" value={email} onChange={(e) => setEmail(e.target.value)} style={input} />

                <label style={label}>Password</label>
                <input type="password" placeholder="Enter your password" value={password} onChange={(e) => setPassword(e.target.value)} style={input} />

                <button onClick={handleLogin} style={{ width: "100%", padding: 14, background: "#2563eb", color: "white", border: "none", borderRadius: 10, fontSize: 15, fontWeight: 700, cursor: "pointer", marginTop: 5 }}>Login</button>

                <p style={{ textAlign: "center", color: "#94a3b8", fontSize: 14 }}>
                    Don't have an account? <a href="/register" style={{ color: "#60a5fa", textDecoration: "none", fontWeight: 600 }}>Register</a>
                </p>
            </div>
        </div>
    );
}