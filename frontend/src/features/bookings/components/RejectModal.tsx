import { useState } from "react";
import { Button, Modal, Textarea } from "../../../components/ui";

interface Props { open: boolean; loading: boolean; onClose: () => void; onSubmit: (reason: string) => void }

// the reason is optional for bookings (the backend accepts 3-300 chars when it is sent)
export function RejectModal({ open, loading, onClose, onSubmit }: Props) {
    const [reason, setReason] = useState("");
    const invalid = reason.trim().length > 0 && reason.trim().length < 3;
    return (
        <Modal open={open} onClose={onClose} title="Reject this request">
            <Textarea placeholder="Reason (optional)" value={reason} maxLength={300} onChange={(e) => setReason(e.target.value)} error={invalid ? "At least 3 characters" : undefined} />
            <Button variant="danger" className="w-full" loading={loading} disabled={invalid} onClick={() => onSubmit(reason.trim())}>Reject</Button>
        </Modal>
    );
}
