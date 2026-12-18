import { api } from "../api/client";
import { AssistantResponse, AssistantSearchInput } from "../../types";

// the backend calls the AI service (the api key never reaches the browser)
export const assistantEndpoints = {
    search: (input: AssistantSearchInput) => api.post<AssistantResponse>("/assistant/search", input),
};
