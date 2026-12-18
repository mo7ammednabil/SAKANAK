import colors from "tailwindcss/colors";

// red and amber keep the default scale (red-600, amber-900...) and add a soft DEFAULT used as a background
export default {
    content: ["./index.html", "./src/**/*.{ts,tsx}"],
    theme: {
        extend: {
            fontFamily: { sans: ["Inter", "sans-serif"] },
            colors: {
                navy: "#163A58",
                dark: "#0A2540",
                bg: "#F5F9FF",
                lb: "#EAF2FF",
                sel: "#D0E4FF",
                mint: "#96F0E1",
                teal: "#006B5E",
                amber: { ...colors.amber, DEFAULT: "#FFDDB0" },
                red: { ...colors.red, DEFAULT: "#FFDAD6" },
            },
        },
    },
};
