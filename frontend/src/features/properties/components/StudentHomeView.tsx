import { Link } from "react-router-dom";
import { useQuery } from "../../../hooks/useQuery";
import { propertyEndpoints } from "../../../services/endpoints";
import { useUser } from "../../../store/AuthContext";
import { HomeSection } from "./HomeSection";

const ACTIONS = [
    ["Find Apartment", "/student/explore"],
    ["Find a Bed", "/student/explore"],
    ["Find Roommates", "/student/community"],
] as const;

export function StudentHomeView() {
    const user = useUser();
    const recommended = useQuery(async () => (await propertyEndpoints.recommended(4)).data, []);
    const recent = useQuery(async () => (await propertyEndpoints.recent(6)).data, []);
    return (
        <div className="space-y-5">
            <h1 className="text-2xl font-bold">Hello, {user.fullName.split(" ")[0]}</h1>
            <div className="grid grid-cols-3 gap-3 text-center">
                {ACTIONS.map(([label, to]) => <Link key={label} to={to} className="card font-medium">{label}</Link>)}
            </div>
            <HomeSection title="Recommended for You" items={recommended.data} loading={recommended.loading} error={recommended.error} onRetry={recommended.reload} columns="sm:grid-cols-2" />
            <HomeSection title="Recently Added" items={recent.data} loading={recent.loading} error={recent.error} onRetry={recent.reload} columns="sm:grid-cols-3" />
        </div>
    );
}
