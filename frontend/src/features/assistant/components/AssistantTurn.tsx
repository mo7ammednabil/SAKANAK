import { Loader2, Sparkles } from "lucide-react";
import { Turn } from "../hooks/useAssistant";
import { ResultCard } from "./ResultCards";

export function AssistantTurn({ turn }: { turn: Turn }) {
    const rtl = turn.response?.language === "ar";
    return (
        <div className="space-y-3">
            <div className="bg-navy text-white rounded-2xl px-4 py-2 ms-auto w-fit max-w-[85%] whitespace-pre-wrap" dir="auto">{turn.query}</div>
            <div className="space-y-3">
                <div className="bg-white rounded-2xl px-4 py-3 shadow-sm w-fit max-w-[85%] flex items-start gap-2 text-sm" dir={rtl ? "rtl" : "ltr"}>
                    <Sparkles size={16} className="text-teal shrink-0 mt-0.5" />
                    {turn.loading && <span className="flex items-center gap-2 text-slate-500"><Loader2 size={14} className="animate-spin" /> Thinking...</span>}
                    {turn.error && <span className="text-red-700">{turn.error}</span>}
                    {turn.response && <span className="font-medium whitespace-pre-wrap">{turn.response.message}</span>}
                </div>
                {turn.response && turn.response.results.length > 0 && (
                    <div className="grid gap-4 sm:grid-cols-2">
                        {turn.response.results.map((result, i) => (
                            <ResultCard key={`${result.type}-${i}`} result={result} />
                        ))}
                    </div>
                )}
            </div>
        </div>
    );
}
