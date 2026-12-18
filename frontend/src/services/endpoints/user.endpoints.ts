import { api } from "../api/client";
import { Profile, UpdateProfileInput } from "../../types";

// LogoutTypeEnum of the backend: ALL = 0, ONE = 1
export const LOGOUT_ALL = 0;
export const LOGOUT_ONE = 1;

export const userEndpoints = {
    profile: () => api.get<Profile>("/user/profile"),
    updateProfile: (input: UpdateProfileInput) => api.patch<Profile>("/user/profile", input),
    switchRole: (role: "student" | "owner") => api.patch<{ role: "student" | "owner" }>("/user/switch-role", { role }),
    logout: (actions: number = LOGOUT_ONE) => api.post<null>("/user/logout", { actions }),
    uploadImage: (file: File) => {
        const form = new FormData();
        form.append("attachment", file);
        return api.upload<string>("/user/profile-image", form, "PATCH");
    },
    verifyUser: (userId: string, verified: boolean) =>
        api.patch<{ _id: string; isVerified: boolean }>(`/user/verify/${userId}`, { verified }),
};
