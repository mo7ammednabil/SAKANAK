import { AssistantResult } from "../../../types";
import { PropertyCard } from "../../properties/components/PropertyCard";
import { money } from "../../../utils/format";

// the property card is the same one of the explore page (the address and the phone stay hidden)
export function ResultCard({ result }: { result: AssistantResult }) {
    if (result.type === "apartment") {
        return <PropertyCard property={result.property} to={`/student/properties/${result.property._id}`} />;
    }
    if (result.type === "bed") {
        return (
            <div className="space-y-2">
                <div className="card bg-lb text-sm">
                    <b>Bed {result.bed.label}</b>{result.bed.roomName ? ` • ${result.bed.roomName}` : ""} • {money(result.bed.price)}/mo
                </div>
                <PropertyCard property={result.property} to={`/student/properties/${result.property._id}`} />
            </div>
        );
    }
    return (
        <div className="card space-y-1 md:col-span-2">
            <div className="font-semibold">{result.faq.question}</div>
            <p className="text-sm text-slate-700 whitespace-pre-wrap">{result.faq.answer}</p>
        </div>
    );
}
