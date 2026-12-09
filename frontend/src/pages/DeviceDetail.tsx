import { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import axios from "axios";

const api = axios.create({ baseURL: "http://localhost:8080/api" });

const statusColors: any = {
    REGISTERED: "#3b82f6",
    AWAITING_COLLECTION: "#f59e0b",
    IN_ASSESSMENT: "#a855f7",
    IN_REPAIR: "#ef4444",
    DONATED: "#10b981",
    HARVESTED: "#14b8a6",
    SENT_TO_RECYCLING: "#f97316",
    RECYCLED: "#22c55e",
    CLOSED: "#64748b",
};

export default function DeviceDetail() {
    const { id } = useParams();
    const navigate = useNavigate();
    const [device, setDevice] = useState<any>(null);
    const [status, setStatus] = useState("");

    useEffect(() => {
        api.get(`/devices/${id}`).then((res) => {
            setDevice(res.data);
            setStatus(res.data.status);
        });
    }, [id]);

    const updateStatus = async () => {
        await api.patch(`/devices/${id}/status`, { status });
        alert("Status updated!");
        navigate(0);
    };

    const deleteDevice = async () => {
        if (!confirm("Are you sure you want to delete thid device?")) return;
        await api.delete(`/devices/${id}`);
        alert("Deleted!");
        navigate("/devices");
    };

    if (!device) return <p style={{ textAlign: "center", marginTop: 50, color: "white", background: "#0f172a", minHeight: "100vh", paddingTop: 50 }}>Loading...</p>;

    return (
        <div style={{ minHeight: "100vh", background: "#0f172a", padding: 24, fontFamily: "'Segoe UI', sans-serif" }}>
            <div style={{ maxWidth: 720, margin: "0 auto" }}>
                <button onClick={() => navigate("/devices")} style={{ background: "none", border: "none", cursor: "pointer", fontSize: 15, color: "#94a3b8", marginBottom: 18, fontWeight: 600 }}>← Back to Devices</button>

                <div style={{ background: "#1e293b", borderRadius: 20, padding: 32, boxShadow: "0 20px 50px rgba(0,0,0,0.5)", border: "1px solid #334155" }}>
                    <div style={{ display: "flex", justifyContent: "space-between", alignItems: "flex-start", gap: 12 }}>
                        <div>
                            <p style={{ color: "#38bdf8", fontSize: 12, fontWeight: 700, letterSpacing: 1.5, margin: 0 }}>DEVICE DETAILS</p>
                            <h2 style={{ margin: "8px 0 0", fontSize: 30, color: "white" }}>{device.brand} {device.model}</h2>
                            <p style={{ color: "#94a3b8", margin: "8px 0 0", fontSize: 15 }}>{device.type} • {device.condition}</p>
                        </div>
                        <span style={{ background: statusColors[device.status], color: "white", padding: "7px 16px", borderRadius: 20, fontSize: 12, fontWeight: 800, letterSpacing: 0.5, whiteSpace: "nowrap" }}>{device.status}</span>
                    </div>

                    <hr style={{ border: "none", borderTop: "1px solid #334155", margin: "26px 0" }} />

                    <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 20, fontSize: 15 }}>
                        <div><b style={{ color: "#94a3b8", fontSize: 12, letterSpacing: 0.5 }}>SERIAL NUMBER</b><div style={{ color: "#e2e8f0", marginTop: 5, fontWeight: 600 }}>{device.serialNumber}</div></div>
                        <div><b style={{ color: "#94a3b8", fontSize: 12, letterSpacing: 0.5 }}>OWNER</b><div style={{ color: "#e2e8f0", marginTop: 5, fontWeight: 600 }}>{device.owner}</div></div>
                        <div><b style={{ color: "#94a3b8", fontSize: 12, letterSpacing: 0.5 }}>NAME</b><div style={{ color: "#e2e8f0", marginTop: 5 }}>{device.name}</div></div>
                        <div><b style={{ color: "#94a3b8", fontSize: 12, letterSpacing: 0.5 }}>TYPE</b><div style={{ color: "#e2e8f0", marginTop: 5 }}>{device.type}</div></div>
                        <div style={{ gridColumn: "span 2" }}><b style={{ color: "#94a3b8", fontSize: 12, letterSpacing: 0.5 }}>DESCRIPTION</b><div style={{ color: "#cbd5e1", marginTop: 5, lineHeight: 1.6 }}>{device.description}</div></div>
                    </div>

                    <div style={{ background: "#0f172a", border: "1px solid #334155", borderRadius: 14, padding: 18, marginTop: 26 }}>
                        <label style={{ fontWeight: 700, fontSize: 14, color: "white" }}>Update Status</label>
                        <div style={{ display: "flex", gap: 10, marginTop: 12 }}>
                            <select value={status} onChange={(e) => setStatus(e.target.value)} style={{ flex: 1, padding: 12, borderRadius: 10, border: "1px solid #475569", outline: "none", background: "#1e293b", color: "white", fontWeight: 600 }}>
                                <option value="REGISTERED">REGISTERED</option>
                                <option value="AWAITING_COLLECTION">AWAITING_COLLECTION</option>
                                <option value="IN_ASSESSMENT">IN_ASSESSMENT</option>
                                <option value="IN_REPAIR">IN_REPAIR</option>
                                <option value="DONATED">DONATED</option>
                                <option value="HARVESTED">HARVESTED</option>
                                <option value="SENT_TO_RECYCLING">SENT_TO_RECYCLING</option>
                                <option value="RECYCLED">RECYCLED</option>
                                <option value="CLOSED">CLOSED</option>
                            </select>
                            <button onClick={updateStatus} style={{ background: "#2563eb", color: "white", border: "none", padding: "0 24px", borderRadius: 10, cursor: "pointer", fontWeight: 700 }}>Update</button>
                        </div>
                    </div>
                    <button onClick={() => navigate(`/edit-device/${device.id}`)} style={{ width: "100%", padding: 13, background: "#2563eb", color: "white", border: "none", borderRadius: 10, fontWeight: 700, cursor: "pointer", marginBottom: 10 }}>
                        Edit Device
                    </button>
                    <button onClick={deleteDevice} style={{ width: "100%", marginTop: 16, background: "rgba(239,68,68,0.12)", color: "#f87171", border: "1px solid rgba(239,68,68,0.3)", padding: 13, borderRadius: 12, cursor: "pointer", fontWeight: 700 }}>Delete Device</button>
                </div>

                <p style={{ textAlign: "center", color: "#475569", fontSize: 12, marginTop: 18 }}>E-Waste Management System • Secure Device Tracking</p>
            </div>
        </div>
    );
}