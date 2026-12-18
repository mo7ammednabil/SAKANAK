export const WIZARD_STEPS = ["Basics", "Details", "Rooms & beds", "Photos", "Review"] as const;

interface Props { step: number; maxStep: number; onGo: (step: number) => void }

export function WizardProgress({ step, maxStep, onGo }: Props) {
    return (
        <ol className="flex gap-1 overflow-x-auto">
            {WIZARD_STEPS.map((label, i) => (
                <li key={label} className="flex-1 min-w-20">
                    <button disabled={i > maxStep} onClick={() => onGo(i)} className={`w-full rounded-xl py-2 text-xs ${i === step ? "bg-navy text-white" : i <= maxStep ? "bg-sel text-navy" : "bg-lb text-slate-400"}`}>
                        {i + 1}. {label}
                    </button>
                </li>
            ))}
        </ol>
    );
}
