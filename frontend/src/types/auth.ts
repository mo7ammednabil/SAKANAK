import { Gender, Language, Role, University } from "./enums";

export interface SessionUser {
    _id: string;
    fullName: string;
    email: string;
    role: Role;
    image: string | null;
}

export interface LoginResult {
    access_token: string;
    refresh_token: string;
    user: SessionUser;
}

export interface SignupInput {
    role: Exclude<Role, "admin">;
    fullName: string;
    email: string;
    phone: string;
    password: string;
}

export interface Profile {
    _id: string;
    fullName: string;
    email: string;
    phone: string | null;
    role: Role;
    gender: Gender | null;
    language: Language;
    image: string | null;
    university: University | null;
    faculty: string | null;
    studentId: string | null;
    emergencyContact: { name: string; relation: string; phone: string } | null;
    isVerified: boolean;
    createdAt: string;
    stats: { bookings?: number; saved?: number; properties?: number; responseRate?: number | null; hostingYears?: number };
}

export type UpdateProfileInput = Partial<Pick<Profile, "fullName" | "gender" | "language" | "university" | "faculty" | "studentId">> & {
    phone?: string;
};
