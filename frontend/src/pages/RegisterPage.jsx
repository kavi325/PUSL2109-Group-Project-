import { useState } from "react";
import { useNavigate } from "react-router-dom";

export default function RegisterPage() {
    const navigate = useNavigate();
    const [name, setName] = useState("");
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");

    const handleRegister = () => {
        if (!name || !email || !password) {
            alert("All fields fill karanna!");
            return;
        }
        localStorage.setItem("userEmail", email);
        alert("Registered Successfully!");
        navigate("/login");
    };

    const input = { width: "100%", padding: "13px 14px", borderRadius: 10, border: "1px solid #334155", background: "#0f172a", color: "white", marginBottom: 14, fontSize: 14, boxSizing: "border-box", outline: "none" };
    const label = { fontSize: 12, fontWeight: 700, color: "#94a3b8", display: "block", marginBottom: 6, letterSpacing: 0.5, textTransform: "uppercase" };

    return (
        <div style={{ minHeight: "100vh", background: "#0b1120", display: "flex", justifyContent: "center", alignItems: "center", padding: 20, fontFamily: "sans-serif" }}>
            <div style={{ background: "#1e293b", width: "100%", maxWidth: 400, padding: 32, borderRadius: 16, border: "1px solid #334155", boxShadow: "0 20px 50px rgba(0,0,0,0.5)" }}>
                <h1 style={{ margin: "0 0 5px", color: "white", textAlign: "center" }}>Create Account</h1>
                <p style={{ color: "#94a3b8", textAlign: "center", marginTop: 0, marginBottom: 25, fontSize: 14 }}>Join to manage your devices</p>

                <label style={label}>Full Name</label>
                <input placeholder="Enter your name" value={name} onChange={(e) => setName(e.target.value)} style={input} />

                <label style={label}>Email</label>
                <input placeholder="Enter your email" value={email} onChange={(e) => setEmail(e.target.value)} style={input} />

                <label style={label}>Password</label>
                <input type="password" placeholder="Create a password" value={password} onChange={(e) => setPassword(e.target.value)} style={input} />

                <button onClick={handleRegister} style={{ width: "100%", padding: 14, background: "#2563eb", color: "white", border: "none", borderRadius: 10, fontSize: 15, fontWeight: 700, cursor: "pointer", marginTop: 5 }}>Register</button>

                <p style={{ textAlign: "center", color: "#94a3b8", fontSize: 14 }}>
                    Already have an account? <a href="/login" style={{ color: "#60a5fa", textDecoration: "none", fontWeight: 600 }}>Login</a>
                </p>
            </div>
        </div>
    );
}