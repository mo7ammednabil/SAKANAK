import { Navigate, Route, Routes } from "react-router-dom";
import { Shell } from "../components/layout/Shell";
import { GuestOnly, RoleGuard } from "../features/auth/components/RoleGuard";

import { SplashPage } from "../pages/auth/SplashPage";
import { OnboardingPage } from "../pages/auth/OnboardingPage";
import { LoginPage } from "../pages/auth/LoginPage";
import { RoleSelectPage } from "../pages/auth/RoleSelectPage";
import { SignupPage } from "../pages/auth/SignupPage";
import { ConfirmOtpPage } from "../pages/auth/ConfirmOtpPage";
import { ForgotPasswordPage } from "../pages/auth/ForgotPasswordPage";

import { StudentHomePage } from "../pages/student/StudentHomePage";
import { ExplorePage } from "../pages/student/ExplorePage";
import { PropertyDetailsPage } from "../pages/student/PropertyDetailsPage";
import { FavoritesPage } from "../pages/student/FavoritesPage";
import { AssistantPage } from "../pages/student/AssistantPage";
import { MyBookingsPage } from "../pages/student/MyBookingsPage";
import { CommunityPage } from "../pages/student/CommunityPage";
import { CreateGroupPage } from "../pages/student/CreateGroupPage";
import { GroupDetailsPage } from "../pages/student/GroupDetailsPage";

import { OwnerDashboardPage } from "../pages/owner/OwnerDashboardPage";
import { OwnerPropertiesPage } from "../pages/owner/OwnerPropertiesPage";
import { PropertyWizardPage } from "../pages/owner/PropertyWizardPage";
import { OccupancyPage } from "../pages/owner/OccupancyPage";
import { OwnerRequestsPage } from "../pages/owner/OwnerRequestsPage";

import { ReviewQueuePage } from "../pages/admin/ReviewQueuePage";

import { NotificationsPage } from "../pages/shared/NotificationsPage";
import { ProfilePage } from "../pages/shared/ProfilePage";

// the routes every role has
const shared = [
    <Route key="notifications" path="notifications" element={<NotificationsPage />} />,
    <Route key="profile" path="profile" element={<ProfilePage />} />,
];

export function AppRouter() {
    return (
        <Routes>
            <Route path="/" element={<SplashPage />} />
            <Route path="/onboarding" element={<GuestOnly><OnboardingPage /></GuestOnly>} />
            <Route path="/login" element={<GuestOnly><LoginPage /></GuestOnly>} />
            <Route path="/role-select" element={<GuestOnly><RoleSelectPage /></GuestOnly>} />
            <Route path="/signup" element={<GuestOnly><SignupPage /></GuestOnly>} />
            <Route path="/confirm-otp" element={<ConfirmOtpPage />} />
            <Route path="/forgot-password" element={<GuestOnly><ForgotPasswordPage /></GuestOnly>} />

            <Route path="/student" element={<RoleGuard role="student"><Shell /></RoleGuard>}>
                <Route index element={<StudentHomePage />} />
                <Route path="explore" element={<ExplorePage />} />
                <Route path="properties/:id" element={<PropertyDetailsPage />} />
                <Route path="bookings" element={<MyBookingsPage />} />
                <Route path="favorites" element={<FavoritesPage />} />
                <Route path="assistant" element={<AssistantPage />} />
                <Route path="community" element={<CommunityPage />} />
                <Route path="community/new" element={<CreateGroupPage />} />
                <Route path="community/:id" element={<GroupDetailsPage />} />
                {shared}
            </Route>

            <Route path="/owner" element={<RoleGuard role="owner"><Shell /></RoleGuard>}>
                <Route index element={<OwnerDashboardPage />} />
                <Route path="properties" element={<OwnerPropertiesPage />} />
                <Route path="properties/new" element={<PropertyWizardPage />} />
                <Route path="properties/:id" element={<OccupancyPage />} />
                <Route path="properties/:id/edit" element={<PropertyWizardPage />} />
                <Route path="requests" element={<OwnerRequestsPage />} />
                {shared}
            </Route>

            <Route path="/admin" element={<RoleGuard role="admin"><Shell /></RoleGuard>}>
                <Route index element={<ReviewQueuePage />} />
                <Route path="notifications" element={<NotificationsPage />} />
                <Route path="profile" element={<ProfilePage />} />
            </Route>

            <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
    );
}
