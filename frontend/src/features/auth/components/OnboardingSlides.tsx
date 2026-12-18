import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { Button } from "../../../components/ui";

const SLIDES = [
    { icon: "🏠", title: "Find student housing easily", text: "Browse verified apartments near your university in Cairo, Giza, Alexandria and more." },
    { icon: "🛏️", title: "Find a room or an available bed", text: "Rent an entire apartment or book a single bed that fits your budget." },
    { icon: "👥", title: "Find roommates and build housing groups", text: "Connect with fellow students and apply together." },
];

export function OnboardingSlides() {
    const [index, setIndex] = useState(0);
    const navigate = useNavigate();
    const slide = SLIDES[index]!;
    const last = index === SLIDES.length - 1;

    return (
        <div className="min-h-screen max-w-md mx-auto p-6 flex flex-col justify-center text-center gap-5">
            <button className="self-end text-slate-500" onClick={() => navigate("/login")}>Skip</button>
            <div className="card py-16 text-5xl">{slide.icon}</div>
            <h2 className="text-2xl font-bold">{slide.title}</h2>
            <p className="text-slate-600">{slide.text}</p>
            <div className="flex gap-2 justify-center">
                {SLIDES.map((_, i) => <span key={i} className={`h-2 rounded-full ${i === index ? "w-8 bg-navy" : "w-2 bg-sel"}`} />)}
            </div>
            <div className="flex gap-3">
                {index > 0 && <Button variant="secondary" className="flex-1" onClick={() => setIndex(index - 1)}>Back</Button>}
                <Button className="flex-1" onClick={() => (last ? navigate("/login") : setIndex(index + 1))}>{last ? "Get Started" : "Next"}</Button>
            </div>
        </div>
    );
}
