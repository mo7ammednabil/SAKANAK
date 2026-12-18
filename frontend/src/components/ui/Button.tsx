import { ButtonHTMLAttributes } from "react";
import { Loader2 } from "lucide-react";

interface Props extends ButtonHTMLAttributes<HTMLButtonElement> {
    variant?: "primary" | "secondary" | "danger";
    loading?: boolean;
}

const CLASS = { primary: "btn", secondary: "btn2", danger: "btn-danger" };

export function Button({ variant = "primary", loading, disabled, className = "", children, ...rest }: Props) {
    return (
        <button className={`${CLASS[variant]} ${className}`} disabled={disabled || loading} {...rest}>
            {loading && <Loader2 size={16} className="animate-spin" />}
            {children}
        </button>
    );
}
