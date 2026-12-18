interface Tab<T extends string> { key: T; label: string; count?: number | undefined }
interface Props<T extends string> { tabs: Tab<T>[]; value: T; onChange: (key: T) => void }

export function Tabs<T extends string>({ tabs, value, onChange }: Props<T>) {
    return (
        <div className="flex gap-2 overflow-x-auto pb-1">
            {tabs.map((tab) => (
                <button
                    key={tab.key}
                    onClick={() => onChange(tab.key)}
                    className={`${tab.key === value ? "btn" : "btn2"} py-2 whitespace-nowrap`}
                >
                    {tab.label}
                    {tab.count !== undefined && <span className="opacity-70">({tab.count})</span>}
                </button>
            ))}
        </div>
    );
}
