import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { AuthLayout } from "../../components/shared/AuthLayout";
import { Button } from "../../components/ui";

const OPTIONS = [
    { key: "student", label: "Student", text: "Find apartments, beds and roommate groups near your university." },
    { key: "owner", label: "Property Owner", text: "List properties, manage beds and review student requests." },
] as const;

export function RoleSelectPage() {
    const [role, setRole] = useState<"student" | "owner">("student");
    const navigate = useNavigate();
    return (
        <AuthLayout title="How will you use SAKANAK?">
            {OPTIONS.map((o) => (
                <button key={o.key} onClick={() => setRole(o.key)} className={`card text-start ${role === o.key ? "bg-sel" : ""}`}>
                    <b>{o.label}</b>
                    <div className="text-sm text-slate-600">{o.text}</div>
                </button>
            ))}
            <Button onClick={() => navigate(`/signup?role=${role}`)}>Continue</Button>
        </AuthLayout>
    );
}
