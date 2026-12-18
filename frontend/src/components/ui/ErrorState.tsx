import { Button } from "./Button";

export function ErrorState({ message, onRetry }: { message: string; onRetry?: () => void }) {
    return (
        <div className="card text-center space-y-3 py-8">
            <p className="text-red-700">{message}</p>
            {onRetry && <Button variant="secondary" onClick={onRetry}>Try again</Button>}
        </div>
    );
}
