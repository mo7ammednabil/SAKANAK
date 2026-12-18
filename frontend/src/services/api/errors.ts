import { ApiFailure } from "../../types";

interface ZodIssueLike { path?: (string | number)[]; message?: string }

export class ApiError extends Error {
    readonly status: number;
    readonly cause: unknown;
    // field -> message, built from the zod issues of the backend "Validation Error"
    readonly fieldErrors: Record<string, string>;

    constructor(status: number, message: string, cause?: unknown) {
        super(message);
        this.name = "ApiError";
        this.status = status;
        this.cause = cause;
        this.fieldErrors = ApiError.toFieldErrors(cause);
    }

    private static toFieldErrors(cause: unknown): Record<string, string> {
        const result: Record<string, string> = {};
        if (!Array.isArray(cause)) return result;
        for (const issue of cause as ZodIssueLike[]) {
            const key = issue.path?.join(".") ?? "";
            if (key && issue.message && !result[key]) result[key] = issue.message;
        }
        return result;
    }

    // the first field message is more useful for a toast than "Validation Error"
    get friendly(): string {
        const first = Object.values(this.fieldErrors)[0];
        return first ?? this.message;
    }
}

export const isFailure = (body: unknown): body is ApiFailure =>
    typeof body === "object" && body !== null && (body as ApiFailure).message === false;

export const errorMessage = (error: unknown): string =>
    error instanceof ApiError ? error.friendly : error instanceof Error ? error.message : "Something went wrong";
