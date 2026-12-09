import { useState } from "react";
import axios from "axios";
import { useNavigate } from "react-router-dom";

export default function AddDevice() {
    const navigate = useNavigate();
    const [errors, setErrors] = useState<any>({});
    const [form, setForm] = useState({
        owner: "",
        name: "",
        type: "Phone",
        brand: "",
        model: "",
        serialNumber: "",
        condition: "Working",
        photoUrl: "",
        description: "",
    });

    const handleChange = (e: any) => {
        setForm({ ...form, [e.target.name]: e.target.value });
        setErrors({ ...errors, [e.target.name]: "" });
    };

    const submit = async () => {
        const e: any = {};
        if (!form.owner.trim()) e.owner = "Owner Name is required!";
        if (!form.name.trim()) e.name = "Device Name is required!";
        if (!form.brand.trim()) e.brand = "Brand is required!";
        if (!form.model.trim()) e.model = "Model is required!";
        if (!form.serialNumber.trim()) e.serialNumber = "Serial Number is required!";
        else if (form.serialNumber.length < 3) e.serialNumber = "Serial Number too short!";
        if (form.photoUrl && !form.photoUrl.startsWith("http")) e.photoUrl = "Photo URL must start with http!";
        if (form.description.length > 200) e.description = "Description max 200 characters!";
        setErrors(e);
        if (Object.keys(e).length > 0) return;

        try {
            await axios.post("http://localhost:8080/api/devices", { ...form, status: "REGISTERED" });
            alert("Device Added!");
            navigate("/devices");
        } catch (err: any) {
            alert("Backend Error: " + JSON.stringify(err.response?.data));
        }
    };

    const label: any = { display: "block", fontSize: 13, fontWeight: 600, color: "#cbd5e1", marginBottom: 7 };
    const input: any = { width: "100%", padding: "12px 14px", border: "1px solid #334155", borderRadius: 12, fontSize: 14, outline: "none", background: "#0f172a", color: "#f1f5f9", boxSizing: "border-box" };
    const errStyle: any = { color: "#f87171", fontSize: 12, marginTop: 4 };
    const field = (name: string, value: string, placeholder: string) => (
        <div>
            <input style={{ ...input, borderColor: errors[name] ? "#ef4444" : "#334155" }} name={name} value={value} onChange={handleChange} placeholder={placeholder} />
            {errors[name] && <div style={errStyle}>{errors[name]}</div>}
        </div>
    );

    return (
        <div style={{ minHeight: "100vh", background: "#020617", padding: "32px 16px", fontFamily: "Segoe UI, sans-serif" }}>
            <div style={{ maxWidth: 780, margin: "auto", background: "#1e293b", borderRadius: 24, overflow: "hidden", boxShadow: "0 20px 50px rgba(0,0,0,0.5)", border: "1px solid #334155" }}>
                <div style={{ background: "linear-gradient(135deg,#7c3aed,#2563eb)", padding: "30px 32px", color: "white" }}>
                    <div style={{ fontSize: 12, letterSpacing: 1.5, fontWeight: 700, opacity: 0.85 }}>DEVICE REGISTRY • NEW ENTRY</div>
                    <h2 style={{ margin: "8px 0 4px", fontSize: 28 }}>Add New Device</h2>
                    <p style={{ margin: 0, opacity: 0.85, fontSize: 14 }}>Fill in the device details to register it in the system.</p>
                </div>

                <div style={{ padding: 32 }}>
                    {form.photoUrl && !errors.photoUrl && (
                        <div style={{ textAlign: "center", marginBottom: 20 }}>
                            <img src={form.photoUrl} alt="preview" style={{ width: 120, height: 120, objectFit: "cover", borderRadius: 18, border: "3px solid #7c3aed" }} />
                        </div>
                    )}

                    <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 18 }}>
                        <div><label style={label}>Owner Name *</label>{field("owner", form.owner, "e.g. Mithsara Dasun")}</div>
                        <div><label style={label}>Device Name *</label>{field("name", form.name, "e.g. MacBook Pro")}</div>
                        <div><label style={label}>Type</label><select style={input} name="type" value={form.type} onChange={handleChange}><option>Phone</option><option>Laptop</option><option>Tablet</option><option>Printer</option><option>Other</option></select></div>
                        <div><label style={label}>Brand *</label>{field("brand", form.brand, "e.g. Apple")}</div>
                        <div><label style={label}>Model *</label>{field("model", form.model, "e.g. iPhone 15")}</div>
                        <div><label style={label}>Serial Number *</label>{field("serialNumber", form.serialNumber, "e.g. SN-12345")}</div>
                        <div><label style={label}>Condition</label><select style={input} name="condition" value={form.condition} onChange={handleChange}><option>Working</option><option>Minor Fault</option><option>Damaged</option><option>Dead</option></select></div>
                        <div><label style={label}>Photo URL</label>{field("photoUrl", form.photoUrl, "https://...")}</div>
                    </div>

                    <div style={{ marginTop: 18 }}>
                        <label style={label}>Description</label>
                        <textarea style={{ ...input, minHeight: 90, resize: "vertical", borderColor: errors.description ? "#ef4444" : "#334155" }} name="description" value={form.description} onChange={handleChange} placeholder="Any notes about this device..." />
                        {errors.description && <div style={errStyle}>{errors.description}</div>}
                        <div style={{ color: "#64748b", fontSize: 12, textAlign: "right" }}>{form.description.length}/200</div>
                    </div>

                    <div style={{ display: "flex", justifyContent: "flex-end", gap: 12, marginTop: 26 }}>
                        <button onClick={() => navigate("/devices")} style={{ padding: "12px 24px", borderRadius: 12, border: "1px solid #475569", background: "#334155", color: "white", fontWeight: 600, cursor: "pointer" }}>Cancel</button>
                        <button onClick={submit} style={{ padding: "12px 28px", borderRadius: 12, border: "none", background: "linear-gradient(135deg,#7c3aed,#2563eb)", color: "white", fontWeight: 700, cursor: "pointer", boxShadow: "0 8px 20px rgba(124,58,237,0.4)" }}>+ Add Device</button>
                    </div>
                </div>
            </div>
        </div>
    );
}
