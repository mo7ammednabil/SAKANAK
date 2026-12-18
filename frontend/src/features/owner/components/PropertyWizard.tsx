import { useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { ErrorState, Spinner } from "../../../components/ui";
import { usePropertyDraft } from "../hooks/usePropertyDraft";
import { WizardProgress } from "./wizard/WizardProgress";
import { BasicsStep } from "./wizard/BasicsStep";
import { DetailsStep } from "./wizard/DetailsStep";
import { RoomsStep } from "./wizard/RoomsStep";
import { PhotosStep } from "./wizard/PhotosStep";
import { SubmitStep } from "./wizard/SubmitStep";

export function PropertyWizard() {
    const { id } = useParams();
    const navigate = useNavigate();
    const { data: property, loading, error, reload } = usePropertyDraft(id);
    const [step, setStep] = useState(0);
    // the owner can jump back, but forward only after the basics exist
    const maxStep = property ? 4 : 0;

    if (id && loading && !property) return <Spinner />;
    if (id && error) return <ErrorState message={error} onRetry={reload} />;

    const go = (next: number) => setStep(Math.min(next, maxStep));
    const afterSave = async () => {
        await reload();
        setStep((s) => s + 1);
    };

    return (
        <div className="space-y-4">
            <h1 className="text-2xl font-bold">{property ? "Edit property" : "Add property"}</h1>
            {property?.status === "underReview" && <p className="card bg-amber text-amber-900 text-sm">This property is under review and cannot be edited now.</p>}
            <WizardProgress step={step} maxStep={maxStep} onGo={go} />
            {step === 0 && (
                <BasicsStep
                    property={property}
                    onSaved={(propertyId) => {
                        // a new draft: move to its edit url (the wizard reloads it) and continue with the details
                        if (!property) navigate(`/owner/properties/${propertyId}/edit`, { replace: true });
                        else void reload();
                        setStep(1);
                    }}
                />
            )}
            {property && step === 1 && <DetailsStep property={property} onSaved={afterSave} />}
            {property && step === 2 && <RoomsStep property={property} onChanged={() => void reload()} onNext={() => setStep(3)} />}
            {property && step === 3 && <PhotosStep property={property} onChanged={() => void reload()} onNext={() => setStep(4)} />}
            {property && step === 4 && <SubmitStep property={property} />}
        </div>
    );
}
