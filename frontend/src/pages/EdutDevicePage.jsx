import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import axios from "axios";

export default function EditDevicePage() {
    const { id } = useParams();
    const navigate = useNavigate();
    const [form, setForm] = useState({ ownerName: "", deviceName: "", brand: "", model: "", serialNumber: "", photoLink: "", description: "", type: "Laptop", status: "Working" });

    useEffect(() => {
        axios.get(`http://localhost:8080/api/devices/${id}`).then(res => setForm(res.data));
    }, [id]);

    const change = (e) => setForm({ ...form, [e.target.name]: e.target.value });

    const update = async () => {
        await axios.put(`http://localhost:8080/api/devices/${id}`, form);
        alert("Updated!");
        navigate(`/devices/${id}`);
    };

    const input = { width: "100%", padding: "12px 14px", borderRadius: 10, border: "1px solid #334155", background: "#0f172a", color: "white", marginBottom: 14, fontSize: 14, boxSizing: "border-box", outline: "none" };
    const label = { fontSize: 12, fontWeight: 700, color: "#94a3b8", display: "block", marginBottom: 6, textTransform: "uppercase" };

    return (
        <div style={{ minHeight: "100vh", background: "#0b1120", display: "flex", justifyContent: "center", padding: 20, fontFamily: "sans-serif" }}>
            <div style={{ background: "#1e293b", width: "100%", maxWidth: 550, padding: 32, borderRadius: 16, border: "1px solid #334155", height: "fit-content" }}>
                <h1 style={{ color: "white", margin: "0 0 20px" }}>Edit Device</h1>
                <label style={label}>Owner Name</label><input name="ownerName" value={form.ownerName || ""} onChange={change} style={input} />
                <label style={label}>Device Name</label><input name="deviceName" value={form.deviceName || ""} onChange={change} style={input} />
                <label style={label}>Brand</label><input name="brand" value={form.brand || ""} onChange={change} style={input} />
                <label style={label}>Model</label><input name="model" value={form.model || ""} onChange={change} style={input} />
                <label style={label}>Serial Number</label><input name="serialNumber" value={form.serialNumber || ""} onChange={change} style={input} />
                <label style={label}>Photo Link</label><input name="photoLink" value={form.photoLink || ""} onChange={change} style={input} />
                <label style={label}>Description</label><textarea name="description" value={form.description || ""} onChange={change} style={{ ...input, height: 70 }} />
                <button onClick={update} style={{ width: "100%", padding: 14, background: "#2563eb", color: "white", border: "none", borderRadius: 10, fontWeight: 700, cursor: "pointer" }}>Save Changes</button>
                <button onClick={() => navigate(`/devices/${id}`)} style={{ width: "100%", padding: 12, background: "none", border: "none", color: "#94a3b8", cursor: "pointer" }}>Cancel</button>
            </div>
        </div>
    );
}