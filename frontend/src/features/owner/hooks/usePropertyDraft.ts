import { useQuery } from "../../../hooks/useQuery";
import { propertyEndpoints } from "../../../services/endpoints";

// the draft being edited by the wizard (the owner always sees the exact address / location)
export const usePropertyDraft = (propertyId: string | undefined) =>
    useQuery(async () => (await propertyEndpoints.details(propertyId as string)).data, [propertyId], !!propertyId);
