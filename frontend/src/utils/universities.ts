import { University } from "../types";

// the display names (the same as the backend property.service)
export const UNIVERSITY_LABEL: Record<University, string> = {
    du_nuba: "Damanhour University - Nubaria Branch",
    du_coll: "Damanhour University Colleges Complex",
    du_nati: "Damanhour National University",
    cairo_univ: "Cairo University",
    ain_shams: "Ain Shams University",
    alex_univ: "Alexandria University",
    mansoura_univ: "Mansoura University",
    tanta_univ: "Tanta University",
    zagazig_univ: "Zagazig University",
    assiut_univ: "Assiut University",
    menoufia_univ: "Menoufia University",
    benha_univ: "Benha University",
    helwan_univ: "Helwan University",
    suez_canal: "Suez Canal University",
    minia_univ: "Minia University",
    fayoum_univ: "Fayoum University",
    beni_suef: "Beni-Suef University",
    sohag_univ: "Sohag University",
    aswan_univ: "Aswan University",
    port_said: "Port Said University",
    suez_univ: "Suez University",
    damietta_univ: "Damietta University",
    kafr_el_sheikh: "Kafr El-Sheikh University",
    sadat_city: "University of Sadat City",
    matrouh_univ: "Matrouh University",
    new_valley: "New Valley University",
    luxor_univ: "Luxor University",
    south_valley: "South Valley University",
    arish_univ: "Arish University",
    other: "Other University",
};

export const universityLabel = (code: string | null | undefined): string =>
    code ? UNIVERSITY_LABEL[code as University] ?? code : "";
