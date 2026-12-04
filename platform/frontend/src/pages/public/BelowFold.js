import ProductOverview from '../../components/landing/ProductOverview';
import ProductShowcase from '../../components/landing/ProductShowcase';
import EmployeeExperience from '../../components/landing/EmployeeExperience';
import AutomationSection from '../../components/landing/AutomationSection';
import ManagerExperience from '../../components/landing/ManagerExperience';
import SecuritySection from '../../components/landing/SecuritySection';
import CTASection from '../../components/landing/CTASection';

/** Everything below the hero, split into its own chunk. */
export default function BelowFold({ onRequestDemo }) {
  return (
    <>
      <ProductOverview />
      <ProductShowcase onRequestDemo={onRequestDemo} />
      <EmployeeExperience />
      <AutomationSection />
      <ManagerExperience />
      <SecuritySection />
      <CTASection onRequestDemo={onRequestDemo} />
    </>
  );
}