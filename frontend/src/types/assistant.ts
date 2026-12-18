import { GenderPolicy, University } from "./enums";
import { PropertyCard } from "./property";

// the AI housing assistant (retrieval only: it returns cards, it does not write answers)
export type AssistantDocumentType = "apartment" | "bed" | "faq";

export interface AssistantSearchInput {
    query: string;
    type?: AssistantDocumentType;
    university?: University;
    maxPrice?: number;
    genderPolicy?: GenderPolicy;
    availableOnly?: boolean;
    limit?: number;
}

export interface AssistantBed { _id: string; label: string; price: number; roomName: string | null }
export interface AssistantFaq { _id: string; question: string; answer: string }

export type AssistantResult =
    | { type: "apartment"; property: PropertyCard }
    | { type: "bed"; bed: AssistantBed; property: PropertyCard }
    | { type: "faq"; faq: AssistantFaq };

export interface AssistantResponse {
    query: string;
    language: "ar" | "en";
    message: string;
    total: number;
    results: AssistantResult[];
}
