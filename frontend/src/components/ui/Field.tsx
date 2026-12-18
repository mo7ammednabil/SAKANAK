import { InputHTMLAttributes, ReactNode, SelectHTMLAttributes, TextareaHTMLAttributes } from "react";

interface FieldProps { label?: string; error?: string | undefined; hint?: string; children: ReactNode }

export function Field({ label, error, hint, children }: FieldProps) {
    return (
        <label className="block space-y-1">
            {label && <span className="text-sm font-medium">{label}</span>}
            {children}
            {hint && !error && <span className="block text-xs text-slate-500">{hint}</span>}
            {error && <span className="block text-xs text-red-600">{error}</span>}
        </label>
    );
}

type InputProps = InputHTMLAttributes<HTMLInputElement> & { label?: string; error?: string | undefined; hint?: string };
export function Input({ label, error, hint, className = "", ...rest }: InputProps) {
    return (
        <Field label={label} error={error} hint={hint}>
            <input className={`inp ${error ? "border-red-400" : ""} ${className}`} {...rest} />
        </Field>
    );
}

type SelectProps = SelectHTMLAttributes<HTMLSelectElement> & { label?: string; error?: string | undefined };
export function Select({ label, error, className = "", children, ...rest }: SelectProps) {
    return (
        <Field label={label} error={error}>
            <select className={`inp ${className}`} {...rest}>{children}</select>
        </Field>
    );
}

type AreaProps = TextareaHTMLAttributes<HTMLTextAreaElement> & { label?: string; error?: string | undefined };
export function Textarea({ label, error, className = "", ...rest }: AreaProps) {
    return (
        <Field label={label} error={error}>
            <textarea className={`inp min-h-24 ${className}`} {...rest} />
        </Field>
    );
}
