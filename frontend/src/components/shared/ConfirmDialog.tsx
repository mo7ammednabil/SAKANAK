import { Button } from "../ui/Button";
import { Modal } from "../ui/Modal";

interface Props {
    open: boolean;
    title: string;
    text: string;
    confirmLabel?: string;
    loading?: boolean;
    onConfirm: () => void;
    onClose: () => void;
}

export function ConfirmDialog({ open, title, text, confirmLabel = "Confirm", loading, onConfirm, onClose }: Props) {
    return (
        <Modal open={open} onClose={onClose} title={title}>
            <p className="text-sm text-slate-600">{text}</p>
            <div className="flex gap-2">
                <Button variant="secondary" className="flex-1" onClick={onClose}>Cancel</Button>
                <Button variant="danger" className="flex-1" loading={loading ?? false} onClick={onConfirm}>{confirmLabel}</Button>
            </div>
        </Modal>
    );
}
