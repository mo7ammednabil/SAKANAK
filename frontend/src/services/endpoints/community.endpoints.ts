import { api } from "../api/client";
import { CreateGroupInput, Group, Paginated, University } from "../../types";

export const communityEndpoints = {
    list: (query: { search?: string; university?: University; page?: number; limit?: number }) =>
        api.get<Paginated<Group>>("/community", { ...query }),
    get: (groupId: string) => api.get<Group>(`/community/${groupId}`),
    create: (input: CreateGroupInput) => api.post<Group>("/community", input),
    join: (groupId: string) => api.post<Group>(`/community/${groupId}/join`),
    accept: (groupId: string, userId: string) => api.patch<Group>(`/community/${groupId}/requests/${userId}/accept`),
    decline: (groupId: string, userId: string) => api.patch<Group>(`/community/${groupId}/requests/${userId}/decline`),
    leave: (groupId: string) => api.delete<Group>(`/community/${groupId}/membership`),
    remove: (groupId: string) => api.delete<{ _id: string }>(`/community/${groupId}`),
};
