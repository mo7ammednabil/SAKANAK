import { University } from "./enums";

export interface GroupMember { _id: string; fullName: string; image: string | null }

export type MembershipState = "creator" | "member" | "requested" | "full" | "none";

// the shape that the backend sends. "requests" exists only for the creator of the group
export interface Group {
    _id: string;
    name: string;
    university: University;
    area: string;
    description: string;
    rentPerPerson: number;
    maxMembers: number;
    creatorId: string;
    members: GroupMember[];
    isFull: boolean;
    membership: MembershipState;
    requests?: GroupMember[];
    createdAt: string;
}

export interface CreateGroupInput {
    name: string;
    university: University;
    area: string;
    description?: string;
    rentPerPerson: number;
    maxMembers: number;
}
