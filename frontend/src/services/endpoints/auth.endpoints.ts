import { api } from "../api/client";
import { LoginResult, SignupInput, SessionUser } from "../../types";

export const authEndpoints = {
    signup: (input: SignupInput) => api.post<SessionUser>("/auth/signup", input, false),
    confirmOtp: (email: string, otp: string) => api.patch<null>("/auth/confirm_otp", { email, otp }),
    resendOtp: (email: string) => api.post<null>("/auth/resend_otp", { email }, false),
    login: (identifier: string, password: string) => api.post<LoginResult>("/auth/login", { identifier, password }, false),
    forgotSendOtp: (email: string) => api.post<null>("/auth/forget_password_send_otp", { email }, false),
    resetPassword: (email: string, otp: string, newPassword: string) =>
        api.patch<null>("/auth/update_password", { email, otp, newPassword }),
};
