import { FormEvent, useEffect, useRef, useState } from "react";
import { Send, Sparkles, Trash2 } from "lucide-react";
import { Button } from "../../../components/ui";
import { useAssistant } from "../hooks/useAssistant";
import { AssistantTurn } from "./AssistantTurn";

export function AssistantPanel() {
    const { turns, ask, busy, clear } = useAssistant();
    const [text, setText] = useState("");
    const bottom = useRef<HTMLDivElement>(null);

    useEffect(() => {
        bottom.current?.scrollIntoView({ behavior: "smooth" });
    }, [turns]);

    const send = (query: string) => {
        const clean = query.trim();
        if (clean.length < 2 || busy) return;
        void ask({ query: clean });
        setText("");
    };

    const submit = (e: FormEvent) => {
        e.preventDefault();
        send(text);
    };

    return (
        <div className="flex flex-col min-h-[calc(100vh-11rem)] justify-between gap-4">
            <div className="space-y-6 flex-1">
                {!turns.length && (
                    <div className="bg-white rounded-2xl px-4 py-3 shadow-sm w-fit max-w-[85%] flex items-start gap-2 text-sm text-slate-700">
                        <Sparkles size={16} className="text-teal shrink-0 mt-0.5" />
                        <span>Hi! Ask me in Arabic or English about apartments, beds, prices, or housing rules.</span>
                    </div>
                )}
                {turns.map((turn) => <AssistantTurn key={turn.id} turn={turn} />)}
                <div ref={bottom} />
            </div>

            <form onSubmit={submit} className="flex gap-2 sticky bottom-20 md:bottom-4 bg-bg pt-2">
                {turns.length > 0 && <Button type="button" variant="secondary" onClick={clear} aria-label="Clear"><Trash2 size={18} /></Button>}
                <input className="inp" dir="auto" placeholder="Type a message..." value={text} maxLength={300} onChange={(e) => setText(e.target.value)} />
                <Button type="submit" disabled={busy || text.trim().length < 2} aria-label="Send"><Send size={18} /></Button>
            </form>
        </div>
    );
}
