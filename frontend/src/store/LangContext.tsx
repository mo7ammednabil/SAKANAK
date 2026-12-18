import { createContext, ReactNode, useCallback, useContext, useEffect, useMemo, useState } from "react";
import { Language } from "../types";
import { translate } from "../localization";
import { getItem, setItem } from "../utils/storage";

interface LangValue {
    lang: Language;
    setLang: (lang: Language) => void;
    t: (key: string) => string;
}

const LangCtx = createContext<LangValue | null>(null);

export function LangProvider({ children }: { children: ReactNode }) {
    const [lang, setLangState] = useState<Language>(() => (getItem("sk_lang") === "ar" ? "ar" : "en"));

    useEffect(() => {
        document.documentElement.dir = lang === "ar" ? "rtl" : "ltr";
        document.documentElement.lang = lang;
    }, [lang]);

    const setLang = useCallback((next: Language) => {
        setItem("sk_lang", next);
        setLangState(next);
    }, []);

    const value = useMemo<LangValue>(() => ({ lang, setLang, t: (key) => translate(lang, key) }), [lang, setLang]);
    return <LangCtx.Provider value={value}>{children}</LangCtx.Provider>;
}

export const useT = (): LangValue => {
    const ctx = useContext(LangCtx);
    if (!ctx) throw new Error("useT must be used inside LangProvider");
    return ctx;
};
