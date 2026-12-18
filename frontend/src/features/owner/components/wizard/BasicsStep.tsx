import { useState } from "react";
import { PropertyDetails, PropertyType } from "../../../../types";
import { Button, Input, Select } from "../../../../components/ui";
import { propertyEndpoints } from "../../../../services/endpoints";
import { useMutation } from "../../../../hooks/useMutation";
import { Errors } from "../../../../utils/validators";

interface Props { property: PropertyDetails | null; onSaved: (propertyId: string) => void }

// create (POST /property) when there is no draft yet, otherwise update the three basic fields
export function BasicsStep({ property, onSaved }: Props) {
    const [title, setTitle] = useState(property?.title ?? "");
    const [type, setType] = useState<PropertyType>(property?.type ?? "apartment");
    const [price, setPrice] = useState<number>(property?.price ?? 4500);
    const [errors, setErrors] = useState<Errors>({});

    const { run, loading } = useMutation(async () => {
        if (property) {
            await propertyEndpoints.update(property._id, { title: title.trim(), type, price });
            return property._id;
        }
        return (await propertyEndpoints.create({ title: title.trim(), type, price })).data._id;
    });

    const save = async () => {
        const found: Errors = {};
        if (title.trim().length < 5 || title.trim().length > 100) found.title = "Title must be 5–100 characters";
        if (!Number.isInteger(price) || price < 100 || price > 200000) found.price = "Price must be between 100 and 200,000";
        setErrors(found);
        if (Object.keys(found).length) return;
        const id = await run();
        if (id) onSaved(id);
    };

    return (
        <div className="space-y-3 max-w-xl">
            <Input label="Title" value={title} onChange={(e) => setTitle(e.target.value)} error={errors.title} />
            <Select label="Type" value={type} onChange={(e) => setType(e.target.value as PropertyType)}>
                <option value="apartment">Apartment</option>
                <option value="sharedRoom">Shared room</option>
            </Select>
            <Input label="Monthly price (EGP)" type="number" value={price} onChange={(e) => setPrice(Number(e.target.value))} error={errors.price} />
            <Button className="w-full" loading={loading} onClick={save}>Save & continue</Button>
        </div>
    );
}
