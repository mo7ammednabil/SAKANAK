import { Language } from "../types";
import { ar } from "./ar";

export const translate = (lang: Language, key: string): string => (lang === "ar" ? ar[key] ?? key : key);
