import TopBar from "./components/TopBar";
import Hero from "./components/Hero";
import Previews from "./components/Previews";
import { Features, UnderTheHood, InstallGuide, Questions } from "./components/ContentSections";
import Specs from "./components/Specs";
import ReleaseNotes from "./components/ReleaseNotes";
import Footer from "./components/Footer";

export default function App() {
  return (
    <>
      <TopBar />
      <main id="top">
        <Hero />
        <Previews />
        <Features />
        <UnderTheHood />
        <Specs />
        <ReleaseNotes />
        <InstallGuide />
        <Questions />
      </main>
      <Footer />
    </>
  );
}
