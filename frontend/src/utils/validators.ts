// the same rules as generalRules.ts of the backend, so the user gets the error before the request
export type Errors = Record<string, string>;

export const emailRule = /^\S+@\S+\.\S+$/;
export const passwordRule = /^(?=.*[A-Z])(?=.*[a-z])(?=.*\d)(?=.*[^A-Za-z0-9]).+$/;
export const egyptPhoneRule = /^(?:\+?20|0)?1[0125]\d{8}$/;

export const validateEmail = (value: string): string | null => (emailRule.test(value.trim()) ? null : "Enter a valid email address.");

export const validatePassword = (value: string): string | null => {
    if (value.length < 8) return "Password must be at least 8 characters long.";
    if (!passwordRule.test(value)) return "Password must contain uppercase, lowercase, number, and special character";
    return null;
};

export const validatePhone = (value: string): string | null =>
    egyptPhoneRule.test(value.replace(/[\s-]/g, "")) ? null : "Enter a valid Egyptian phone number.";

export const validateName = (value: string): string | null =>
    value.trim().length >= 3 && value.trim().length <= 80 ? null : "Full name must be between 3 and 80 characters.";

export const validateOtp = (value: string): string | null => (/^\d{6}$/.test(value) ? null : "otp must be 6 digits");

// removes the empty entries so the result can be checked with Object.keys(...).length
export const clean = (errors: Record<string, string | null>): Errors =>
    Object.fromEntries(Object.entries(errors).filter(([, v]) => v !== null)) as Errors;
