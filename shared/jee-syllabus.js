import { dayKey, uid } from './core.js';
import { DEFAULT_AI_MODEL } from './ai-models.js';
import { generate as generateDirectAI } from '../backend/ai.js';

export const SYLLABUS_STORAGE_KEY = 'regain.jeeSyllabus.v1';

// Format: [id, classLevel(11|12), subject, chapterTitle, "Topic:Sub1|Sub2;Topic2:Sub3|Sub4"]
const RAW_CATALOG = [
  ['p11_units', 11, 'Physics', 'Units, Dimensions & Errors', 'Physical Quantities & SI Units:Fundamental Units|Derived Units|Supplementary Units|SI Prefixes & Conversions|Order of Magnitude|Physical Quantities & SI Units — Standard JEE Main PYQ Models|Physical Quantities & SI Units — JEE Advanced Multi-Concept Problems|Physical Quantities & SI Units — Graph Interpretation & Slope/Area|Physical Quantities & SI Units — Dimensional & Limiting Case Checks|Physical Quantities & SI Units — NCERT Exemplar & Experimental Cases;Dimensional Analysis & Errors:Dimensional Formulae|Principle of Homogeneity|Deriving Relations|Absolute Relative & % Error|Vernier Callipers & Screw Gauge|Dimensional Analysis & Errors — Standard JEE Main PYQ Models|Dimensional Analysis & Errors — JEE Advanced Multi-Concept Problems|Dimensional Analysis & Errors — Graph Interpretation & Slope/Area|Dimensional Analysis & Errors — Dimensional & Limiting Case Checks|Dimensional Analysis & Errors — NCERT Exemplar & Experimental Cases'],
  ['p11_1d', 11, 'Physics', 'Motion in a Straight Line (1D)', 'Kinematics & Calculus:Frame of Reference|Distance vs Displacement|Average vs Instantaneous Velocity|Uniformly Accelerated Motion|nth Second Displacement|Motion Under Gravity|Variable Acceleration (Calculus)|Kinematics & Calculus — Standard JEE Main PYQ Models|Kinematics & Calculus — JEE Advanced Multi-Concept Problems|Kinematics & Calculus — Graph Interpretation & Slope/Area;Motion Graphs:Position-Time (x-t) Graphs|Velocity-Time (v-t) Graphs|Acceleration-Time (a-t) Graphs|Area & Slope Conversions|Motion Graphs — Standard JEE Main PYQ Models|Motion Graphs — JEE Advanced Multi-Concept Problems|Motion Graphs — Graph Interpretation & Slope/Area|Motion Graphs — Dimensional & Limiting Case Checks|Motion Graphs — NCERT Exemplar & Experimental Cases|Motion Graphs — Vector & Sign Convention Pitfalls'],
  ['p11_2d', 11, 'Physics', 'Motion in a Plane & Vectors (2D)', 'Vectors & 2D Kinematics:Unit & Resolution of Vectors|Triangle & Parallelogram Law|Dot & Cross Product|Relative Velocity in 2D|Rain-Man & River-Boat Problems|Vectors & 2D Kinematics — Standard JEE Main PYQ Models|Vectors & 2D Kinematics — JEE Advanced Multi-Concept Problems|Vectors & 2D Kinematics — Graph Interpretation & Slope/Area|Vectors & 2D Kinematics — Dimensional & Limiting Case Checks|Vectors & 2D Kinematics — NCERT Exemplar & Experimental Cases;Projectile & Circular Motion:Ground-to-Ground Projectile|Horizontal Projectile from Height|Projectile on Inclined Plane|Equation of Trajectory|Uniform Circular Motion & Centripetal Acc|Projectile & Circular Motion — Standard JEE Main PYQ Models|Projectile & Circular Motion — JEE Advanced Multi-Concept Problems|Projectile & Circular Motion — Graph Interpretation & Slope/Area|Projectile & Circular Motion — Dimensional & Limiting Case Checks|Projectile & Circular Motion — NCERT Exemplar & Experimental Cases'],
  ['p11_nlm', 11, 'Physics', 'Laws of Motion & Friction', 'Newton’s Laws & Constraints:Inertia & First Law|Second Law & Impulse|Third Law & Action-Reaction|Free Body Diagrams (FBD)|Pulley & Wedge Constraints|Pseudo Forces|Newton’s Laws & Constraints — Standard JEE Main PYQ Models|Newton’s Laws & Constraints — JEE Advanced Multi-Concept Problems|Newton’s Laws & Constraints — Graph Interpretation & Slope/Area|Newton’s Laws & Constraints — Dimensional & Limiting Case Checks;Friction & Circular Dynamics:Static & Kinetic Friction|Angle of Friction & Repose|Block-on-Block Friction|Banking of Roads & Bending|Friction & Circular Dynamics — Standard JEE Main PYQ Models|Friction & Circular Dynamics — JEE Advanced Multi-Concept Problems|Friction & Circular Dynamics — Graph Interpretation & Slope/Area|Friction & Circular Dynamics — Dimensional & Limiting Case Checks|Friction & Circular Dynamics — NCERT Exemplar & Experimental Cases|Friction & Circular Dynamics — Vector & Sign Convention Pitfalls'],
  ['p11_wep', 11, 'Physics', 'Work, Energy & Power', 'Work & Energy Theorem:Work by Constant Force|Work by Variable Force|Work-Energy Theorem|Conservative vs Non-Conservative Forces|Gravitational & Spring PE|Work & Energy Theorem — Standard JEE Main PYQ Models|Work & Energy Theorem — JEE Advanced Multi-Concept Problems|Work & Energy Theorem — Graph Interpretation & Slope/Area|Work & Energy Theorem — Dimensional & Limiting Case Checks|Work & Energy Theorem — NCERT Exemplar & Experimental Cases;Conservation, Power & Collisions:Conservation of Mechanical Energy|Vertical Circular Motion|Instantaneous & Average Power|Elastic & Inelastic Collisions|Coefficient of Restitution (e)|Conservation, Power & Collisions — Standard JEE Main PYQ Models|Conservation, Power & Collisions — JEE Advanced Multi-Concept Problems|Conservation, Power & Collisions — Graph Interpretation & Slope/Area|Conservation, Power & Collisions — Dimensional & Limiting Case Checks|Conservation, Power & Collisions — NCERT Exemplar & Experimental Cases'],
  ['p11_com', 11, 'Physics', 'System of Particles & Centre of Mass', 'Centre of Mass:COM of Discrete Particles|COM of Continuous Bodies|COM of Cavities (Negative Mass)|Motion of COM & Zero External Force|Velocity & Acceleration of COM|Centre of Mass — Standard JEE Main PYQ Models|Centre of Mass — JEE Advanced Multi-Concept Problems|Centre of Mass — Graph Interpretation & Slope/Area|Centre of Mass — Dimensional & Limiting Case Checks|Centre of Mass — NCERT Exemplar & Experimental Cases;Linear Momentum & Collisions:Conservation of Linear Momentum|Impulse-Momentum Theorem|Recoil & Explosion Problems|Variable Mass Rockets|Centre of Mass Frame|Linear Momentum & Collisions — Standard JEE Main PYQ Models|Linear Momentum & Collisions — JEE Advanced Multi-Concept Problems|Linear Momentum & Collisions — Graph Interpretation & Slope/Area|Linear Momentum & Collisions — Dimensional & Limiting Case Checks|Linear Momentum & Collisions — NCERT Exemplar & Experimental Cases'],
  ['p11_rot', 11, 'Physics', 'Rotational Motion', 'Moment of Inertia & Torque:Angular Kinematics|Moment of Inertia of Standard Bodies|Parallel & Perpendicular Axis Theorems|Torque & Rotational Equilibrium|Angular Momentum Conservation|Moment of Inertia & Torque — Standard JEE Main PYQ Models|Moment of Inertia & Torque — JEE Advanced Multi-Concept Problems|Moment of Inertia & Torque — Graph Interpretation & Slope/Area|Moment of Inertia & Torque — Dimensional & Limiting Case Checks|Moment of Inertia & Torque — NCERT Exemplar & Experimental Cases;Rolling Motion:Rotational Kinetic Energy|Pure Rolling Condition|Rolling on Inclined Plane|Instantaneous Axis of Rotation|Toppling & Sliding vs Rolling|Rolling Motion — Standard JEE Main PYQ Models|Rolling Motion — JEE Advanced Multi-Concept Problems|Rolling Motion — Graph Interpretation & Slope/Area|Rolling Motion — Dimensional & Limiting Case Checks|Rolling Motion — NCERT Exemplar & Experimental Cases'],
  ['p11_gravitation', 11, 'Physics', 'Gravitation', 'Law & Gravitational Field:Newton’s Universal Law|Gravitational Field Intensity|Field Due to Ring Disc & Shell|Field Inside Solid Sphere|Variation of g with Altitude Depth & Rotation|Law & Gravitational Field — Standard JEE Main PYQ Models|Law & Gravitational Field — JEE Advanced Multi-Concept Problems|Law & Gravitational Field — Graph Interpretation & Slope/Area|Law & Gravitational Field — Dimensional & Limiting Case Checks|Law & Gravitational Field — NCERT Exemplar & Experimental Cases;Potential, Orbits & Satellites:Gravitational Potential & PE|Escape Velocity|Orbital Velocity & Time Period|Geostationary & Polar Satellites|Kepler’s Three Laws|Potential, Orbits & Satellites — Standard JEE Main PYQ Models|Potential, Orbits & Satellites — JEE Advanced Multi-Concept Problems|Potential, Orbits & Satellites — Graph Interpretation & Slope/Area|Potential, Orbits & Satellites — Dimensional & Limiting Case Checks|Potential, Orbits & Satellites — NCERT Exemplar & Experimental Cases'],
  ['p11_solids', 11, 'Physics', 'Mechanical Properties of Solids', 'Stress, Strain & Hooke’s Law:Deforming Force & Elasticity|Types of Stress & Strain|Stress-Strain Curve|Hooke’s Law & Proportional Limit|Elastomers & Hysteresis|Stress, Strain & Hooke’s Law — Standard JEE Main PYQ Models|Stress, Strain & Hooke’s Law — JEE Advanced Multi-Concept Problems|Stress, Strain & Hooke’s Law — Graph Interpretation & Slope/Area|Stress, Strain & Hooke’s Law — Dimensional & Limiting Case Checks|Stress, Strain & Hooke’s Law — NCERT Exemplar & Experimental Cases;Elastic Moduli & Energy:Young’s Modulus (Y)|Bulk Modulus & Compressibility|Shear Modulus (Rigidity)|Poisson’s Ratio|Elastic Potential Energy in Stretched Wire|Elastic Moduli & Energy — Standard JEE Main PYQ Models|Elastic Moduli & Energy — JEE Advanced Multi-Concept Problems|Elastic Moduli & Energy — Graph Interpretation & Slope/Area|Elastic Moduli & Energy — Dimensional & Limiting Case Checks|Elastic Moduli & Energy — NCERT Exemplar & Experimental Cases'],
  ['p11_fluids', 11, 'Physics', 'Mechanical Properties of Fluids', 'Fluid Statics & Dynamics:Pascal’s Law & Hydraulic Lift|Hydrostatic Pressure|Archimedes Principle & Floatation|Equation of Continuity|Bernoulli’s Theorem & Torricelli’s Law|Fluid Statics & Dynamics — Standard JEE Main PYQ Models|Fluid Statics & Dynamics — JEE Advanced Multi-Concept Problems|Fluid Statics & Dynamics — Graph Interpretation & Slope/Area|Fluid Statics & Dynamics — Dimensional & Limiting Case Checks|Fluid Statics & Dynamics — NCERT Exemplar & Experimental Cases;Viscosity & Surface Tension:Newton’s Law of Viscosity|Stokes Law & Terminal Velocity|Surface Tension & Surface Energy|Excess Pressure in Drops & Bubbles|Capillary Rise|Viscosity & Surface Tension — Standard JEE Main PYQ Models|Viscosity & Surface Tension — JEE Advanced Multi-Concept Problems|Viscosity & Surface Tension — Graph Interpretation & Slope/Area|Viscosity & Surface Tension — Dimensional & Limiting Case Checks|Viscosity & Surface Tension — NCERT Exemplar & Experimental Cases'],
  ['p11_thermal', 11, 'Physics', 'Thermal Properties of Matter & Heat Transfer', 'Thermal Expansion & Calorimetry:Linear Area & Volume Expansion|Apparent Expansion of Liquids|Thermal Stress|Specific & Latent Heat|Principle of Calorimetry|Thermal Expansion & Calorimetry — Standard JEE Main PYQ Models|Thermal Expansion & Calorimetry — JEE Advanced Multi-Concept Problems|Thermal Expansion & Calorimetry — Graph Interpretation & Slope/Area|Thermal Expansion & Calorimetry — Dimensional & Limiting Case Checks|Thermal Expansion & Calorimetry — NCERT Exemplar & Experimental Cases;Heat Transfer:Thermal Conduction & Series-Parallel Rods|Radial Conduction|Convection|Stefan-Boltzmann & Kirchhoff’s Law|Wien’s Law & Newton’s Cooling|Heat Transfer — Standard JEE Main PYQ Models|Heat Transfer — JEE Advanced Multi-Concept Problems|Heat Transfer — Graph Interpretation & Slope/Area|Heat Transfer — Dimensional & Limiting Case Checks|Heat Transfer — NCERT Exemplar & Experimental Cases'],
  ['p11_thermo', 11, 'Physics', 'Thermodynamics', 'First Law & Processes:Thermal Equilibrium & Zeroth Law|Internal Energy Work & Heat|First Law of Thermodynamics|Isothermal & Isobaric Processes|Isochoric & Adiabatic Processes|First Law & Processes — Standard JEE Main PYQ Models|First Law & Processes — JEE Advanced Multi-Concept Problems|First Law & Processes — Graph Interpretation & Slope/Area|First Law & Processes — Dimensional & Limiting Case Checks|First Law & Processes — NCERT Exemplar & Experimental Cases;Second Law & Heat Engines:Polytropic Processes|Reversible vs Irreversible|Carnot Engine & Efficiency|Refrigerator & Heat Pump|Second Law & Entropy|Second Law & Heat Engines — Standard JEE Main PYQ Models|Second Law & Heat Engines — JEE Advanced Multi-Concept Problems|Second Law & Heat Engines — Graph Interpretation & Slope/Area|Second Law & Heat Engines — Dimensional & Limiting Case Checks|Second Law & Heat Engines — NCERT Exemplar & Experimental Cases'],
  ['p11_ktg', 11, 'Physics', 'Kinetic Theory of Gases (KTG)', 'Gas Laws & Pressure:Ideal Gas Equation|Boyle Charles & Avogadro Laws|Assumptions of KTG|Pressure Exerted by Ideal Gas|Dalton’s Law of Partial Pressures|Gas Laws & Pressure — Standard JEE Main PYQ Models|Gas Laws & Pressure — JEE Advanced Multi-Concept Problems|Gas Laws & Pressure — Graph Interpretation & Slope/Area|Gas Laws & Pressure — Dimensional & Limiting Case Checks|Gas Laws & Pressure — NCERT Exemplar & Experimental Cases;Speeds & Degrees of Freedom:RMS Average & Most Probable Speeds|Maxwell-Boltzmann Distribution|Kinetic Interpretation of Temperature|Degrees of Freedom & Equipartition|Specific Heats (Cp, Cv) & Mean Free Path|Speeds & Degrees of Freedom — Standard JEE Main PYQ Models|Speeds & Degrees of Freedom — JEE Advanced Multi-Concept Problems|Speeds & Degrees of Freedom — Graph Interpretation & Slope/Area|Speeds & Degrees of Freedom — Dimensional & Limiting Case Checks|Speeds & Degrees of Freedom — NCERT Exemplar & Experimental Cases'],
  ['p11_shm', 11, 'Physics', 'Oscillations (SHM)', 'SHM Kinematics & Energy:Equation of SHM & Phase|Velocity & Acceleration in SHM|Force Law & Restoring Torque|Kinetic & Potential Energy in SHM|SHM as Projection of Circular Motion|SHM Kinematics & Energy — Standard JEE Main PYQ Models|SHM Kinematics & Energy — JEE Advanced Multi-Concept Problems|SHM Kinematics & Energy — Graph Interpretation & Slope/Area|SHM Kinematics & Energy — Dimensional & Limiting Case Checks|SHM Kinematics & Energy — NCERT Exemplar & Experimental Cases;Pendulums & Spring Systems:Series & Parallel Spring Combinations|Cut Spring & Reduced Mass|Simple & Physical Pendulum|Superposition of SHMs|Damped Forced & Resonance|Pendulums & Spring Systems — Standard JEE Main PYQ Models|Pendulums & Spring Systems — JEE Advanced Multi-Concept Problems|Pendulums & Spring Systems — Graph Interpretation & Slope/Area|Pendulums & Spring Systems — Dimensional & Limiting Case Checks|Pendulums & Spring Systems — NCERT Exemplar & Experimental Cases'],
  ['p11_waves', 11, 'Physics', 'Mechanical Waves & Sound', 'Travelling Waves:Transverse vs Longitudinal Waves|Progressive Wave Equation|Speed of Wave on String|Speed of Sound & Laplace Correction|Intensity & Loudness (dB)|Travelling Waves — Standard JEE Main PYQ Models|Travelling Waves — JEE Advanced Multi-Concept Problems|Travelling Waves — Graph Interpretation & Slope/Area|Travelling Waves — Dimensional & Limiting Case Checks|Travelling Waves — NCERT Exemplar & Experimental Cases;Standing Waves & Doppler:Interference of Waves|Reflection at Fixed & Free Ends|Standing Waves on String & Organ Pipes|Beats & Tuning Forks|Doppler Effect|Standing Waves & Doppler — Standard JEE Main PYQ Models|Standing Waves & Doppler — JEE Advanced Multi-Concept Problems|Standing Waves & Doppler — Graph Interpretation & Slope/Area|Standing Waves & Doppler — Dimensional & Limiting Case Checks|Standing Waves & Doppler — NCERT Exemplar & Experimental Cases'],
  ['p12_electro', 12, 'Physics', 'Electrostatics & Gauss’s Law', 'Charges & Electric Field:Quantization & Conservation|Coulomb’s Law & Superposition|Null Point & Equilibrium|Electric Field Lines|Field of Ring Arc & Charged Wire|Charges & Electric Field — Standard JEE Main PYQ Models|Charges & Electric Field — JEE Advanced Multi-Concept Problems|Charges & Electric Field — Graph Interpretation & Slope/Area|Charges & Electric Field — Dimensional & Limiting Case Checks|Charges & Electric Field — NCERT Exemplar & Experimental Cases;Dipole & Gauss’s Law:Electric Dipole Moment|Field & Torque on Dipole|Electric Flux|Gauss’s Law Statement|Field of Sphere Cylinder & Plane Sheet|Dipole & Gauss’s Law — Standard JEE Main PYQ Models|Dipole & Gauss’s Law — JEE Advanced Multi-Concept Problems|Dipole & Gauss’s Law — Graph Interpretation & Slope/Area|Dipole & Gauss’s Law — Dimensional & Limiting Case Checks|Dipole & Gauss’s Law — NCERT Exemplar & Experimental Cases'],
  ['p12_cap', 12, 'Physics', 'Electrostatic Potential & Capacitance', 'Potential & Conductors:Electrostatic Potential & Difference|Potential Due to Point Charge & Dipole|Relation E = -dV/dr|Equipotential Surfaces|Electrostatic Potential Energy & Shielding|Potential & Conductors — Standard JEE Main PYQ Models|Potential & Conductors — JEE Advanced Multi-Concept Problems|Potential & Conductors — Graph Interpretation & Slope/Area|Potential & Conductors — Dimensional & Limiting Case Checks|Potential & Conductors — NCERT Exemplar & Experimental Cases;Capacitors & Dielectrics:Parallel Plate Capacitor|Spherical & Cylindrical Capacitors|Series & Parallel Combinations|Dielectrics & Energy Stored|RC Charging & Discharging|Capacitors & Dielectrics — Standard JEE Main PYQ Models|Capacitors & Dielectrics — JEE Advanced Multi-Concept Problems|Capacitors & Dielectrics — Graph Interpretation & Slope/Area|Capacitors & Dielectrics — Dimensional & Limiting Case Checks|Capacitors & Dielectrics — NCERT Exemplar & Experimental Cases'],
  ['p12_current', 12, 'Physics', 'Current Electricity', 'Conduction & Circuits:Drift Velocity & Mobility|Ohm’s Law & Resistivity|Temperature Dependence|Series & Parallel Resistors|Kirchhoff’s KCL & KVL|Conduction & Circuits — Standard JEE Main PYQ Models|Conduction & Circuits — JEE Advanced Multi-Concept Problems|Conduction & Circuits — Graph Interpretation & Slope/Area|Conduction & Circuits — Dimensional & Limiting Case Checks|Conduction & Circuits — NCERT Exemplar & Experimental Cases;Cells & Measuring Instruments:EMF & Internal Resistance|Grouping of Cells|Wheatstone & Meter Bridge|Potentiometer Applications|Ammeter & Voltmeter Conversion|Cells & Measuring Instruments — Standard JEE Main PYQ Models|Cells & Measuring Instruments — JEE Advanced Multi-Concept Problems|Cells & Measuring Instruments — Graph Interpretation & Slope/Area|Cells & Measuring Instruments — Dimensional & Limiting Case Checks|Cells & Measuring Instruments — NCERT Exemplar & Experimental Cases'],
  ['p12_magnetism', 12, 'Physics', 'Moving Charges & Magnetism', 'Magnetic Fields:Biot-Savart Law|Field of Straight Wire & Arc|Field on Axis of Loop|Ampere’s Circuital Law|Solenoid & Toroid|Magnetic Fields — Standard JEE Main PYQ Models|Magnetic Fields — JEE Advanced Multi-Concept Problems|Magnetic Fields — Graph Interpretation & Slope/Area|Magnetic Fields — Dimensional & Limiting Case Checks|Magnetic Fields — NCERT Exemplar & Experimental Cases;Forces & Galvanometer:Lorentz Force & Helical Path|Cyclotron|Force on Wire & Parallel Currents|Torque on Loop & Magnetic Dipole|Moving Coil Galvanometer|Forces & Galvanometer — Standard JEE Main PYQ Models|Forces & Galvanometer — JEE Advanced Multi-Concept Problems|Forces & Galvanometer — Graph Interpretation & Slope/Area|Forces & Galvanometer — Dimensional & Limiting Case Checks|Forces & Galvanometer — NCERT Exemplar & Experimental Cases'],
  ['p12_mag_matter', 12, 'Physics', 'Magnetism & Matter', 'Bar Magnet & Earth Magnetism:Bar Magnet as Equivalent Solenoid|Axial & Equatorial Field|Torque & PE in Uniform Field|Gauss’s Law in Magnetism|Earth’s Magnetic Elements (Dip/Declination)|Bar Magnet & Earth Magnetism — Standard JEE Main PYQ Models|Bar Magnet & Earth Magnetism — JEE Advanced Multi-Concept Problems|Bar Magnet & Earth Magnetism — Graph Interpretation & Slope/Area|Bar Magnet & Earth Magnetism — Dimensional & Limiting Case Checks|Bar Magnet & Earth Magnetism — NCERT Exemplar & Experimental Cases;Magnetic Materials:Magnetization & Intensity|Susceptibility & Permeability|Diamagnetic Materials|Paramagnetic Materials|Ferromagnetic Hysteresis & Curie’s Law|Magnetic Materials — Standard JEE Main PYQ Models|Magnetic Materials — JEE Advanced Multi-Concept Problems|Magnetic Materials — Graph Interpretation & Slope/Area|Magnetic Materials — Dimensional & Limiting Case Checks|Magnetic Materials — NCERT Exemplar & Experimental Cases'],
  ['p12_emi', 12, 'Physics', 'Electromagnetic Induction (EMI)', 'Faraday’s Laws & Motional EMF:Magnetic Flux|Faraday’s Laws of Induction|Lenz’s Law & Energy Conservation|Motional EMF in Straight Rod|Rotating Rod & Induced Electric Field|Faraday’s Laws & Motional EMF — Standard JEE Main PYQ Models|Faraday’s Laws & Motional EMF — JEE Advanced Multi-Concept Problems|Faraday’s Laws & Motional EMF — Graph Interpretation & Slope/Area|Faraday’s Laws & Motional EMF — Dimensional & Limiting Case Checks|Faraday’s Laws & Motional EMF — NCERT Exemplar & Experimental Cases;Inductance & LR Circuits:Eddy Currents|Self-Inductance (L) of Solenoid|Mutual Inductance (M)|Energy Stored in Inductor|LR Growth & Decay Circuits|Inductance & LR Circuits — Standard JEE Main PYQ Models|Inductance & LR Circuits — JEE Advanced Multi-Concept Problems|Inductance & LR Circuits — Graph Interpretation & Slope/Area|Inductance & LR Circuits — Dimensional & Limiting Case Checks|Inductance & LR Circuits — NCERT Exemplar & Experimental Cases'],
  ['p12_ac', 12, 'Physics', 'Alternating Current (AC)', 'AC Basics & Phasors:Mean & RMS Values|AC Through Pure Resistor|AC Through Pure Inductor|AC Through Pure Capacitor|Phasor Diagrams & Reactance|AC Basics & Phasors — Standard JEE Main PYQ Models|AC Basics & Phasors — JEE Advanced Multi-Concept Problems|AC Basics & Phasors — Graph Interpretation & Slope/Area|AC Basics & Phasors — Dimensional & Limiting Case Checks|AC Basics & Phasors — NCERT Exemplar & Experimental Cases;LCR, Resonance & Transformers:Series LCR & Impedance|Resonance & Quality Factor (Q)|Power Factor & Wattless Current|LC Oscillations|Transformers & Transmission Losses|LCR, Resonance & Transformers — Standard JEE Main PYQ Models|LCR, Resonance & Transformers — JEE Advanced Multi-Concept Problems|LCR, Resonance & Transformers — Graph Interpretation & Slope/Area|LCR, Resonance & Transformers — Dimensional & Limiting Case Checks|LCR, Resonance & Transformers — NCERT Exemplar & Experimental Cases'],
  ['p12_em_waves', 12, 'Physics', 'Electromagnetic Waves (EM Waves)', 'Maxwell & Displacement Current:Ampere-Maxwell Law|Displacement Current|Consistency of Ampere’s Law|Maxwell’s Four Equations|Origin of EM Waves|Maxwell & Displacement Current — Standard JEE Main PYQ Models|Maxwell & Displacement Current — JEE Advanced Multi-Concept Problems|Maxwell & Displacement Current — Graph Interpretation & Slope/Area|Maxwell & Displacement Current — Dimensional & Limiting Case Checks|Maxwell & Displacement Current — NCERT Exemplar & Experimental Cases;Properties & Spectrum:Transverse Nature of EM Waves|Speed c = 1/√(μ0ε0)|Energy Density & Poynting Vector|Momentum & Radiation Pressure|Full Electromagnetic Spectrum|Properties & Spectrum — Standard JEE Main PYQ Models|Properties & Spectrum — JEE Advanced Multi-Concept Problems|Properties & Spectrum — Graph Interpretation & Slope/Area|Properties & Spectrum — Dimensional & Limiting Case Checks|Properties & Spectrum — NCERT Exemplar & Experimental Cases'],
  ['p12_ray', 12, 'Physics', 'Ray Optics & Optical Instruments', 'Reflection, Refraction & Prisms:Plane & Spherical Mirrors|Snell’s Law & Apparent Depth|Total Internal Reflection (TIR)|Refraction Through Prism|Minimum Deviation & Dispersion|Reflection, Refraction & Prisms — Standard JEE Main PYQ Models|Reflection, Refraction & Prisms — JEE Advanced Multi-Concept Problems|Reflection, Refraction & Prisms — Graph Interpretation & Slope/Area|Reflection, Refraction & Prisms — Dimensional & Limiting Case Checks|Reflection, Refraction & Prisms — NCERT Exemplar & Experimental Cases;Lenses & Optical Instruments:Refraction at Spherical Surfaces|Thin Lens & Lens Maker’s Formula|Combination & Silvered Lenses|Simple & Compound Microscope|Astronomical Telescope|Lenses & Optical Instruments — Standard JEE Main PYQ Models|Lenses & Optical Instruments — JEE Advanced Multi-Concept Problems|Lenses & Optical Instruments — Graph Interpretation & Slope/Area|Lenses & Optical Instruments — Dimensional & Limiting Case Checks|Lenses & Optical Instruments — NCERT Exemplar & Experimental Cases'],
  ['p12_wave_optics', 12, 'Physics', 'Wave Optics', 'Huygens & Interference:Wavefront & Huygens Principle|Coherent Sources|Young’s Double Slit (YDSE)|Fringe Width & Intensity Ratio|Thin Film & Slab Shift in YDSE|Huygens & Interference — Standard JEE Main PYQ Models|Huygens & Interference — JEE Advanced Multi-Concept Problems|Huygens & Interference — Graph Interpretation & Slope/Area|Huygens & Interference — Dimensional & Limiting Case Checks|Huygens & Interference — NCERT Exemplar & Experimental Cases;Diffraction & Polarization:Single Slit Diffraction|Central Maximum Width|Resolving Power|Polarization & Malus’s Law|Brewster’s Law & Polaroids|Diffraction & Polarization — Standard JEE Main PYQ Models|Diffraction & Polarization — JEE Advanced Multi-Concept Problems|Diffraction & Polarization — Graph Interpretation & Slope/Area|Diffraction & Polarization — Dimensional & Limiting Case Checks|Diffraction & Polarization — NCERT Exemplar & Experimental Cases'],
  ['p12_dual', 12, 'Physics', 'Dual Nature of Radiation & Matter', 'Photoelectric Effect:Electron Emission & Work Function|Hertz & Lenard Observations|Einstein’s Photoelectric Equation|Stopping Potential & Threshold Frequency|Intensity vs Frequency Graphs|Photoelectric Effect — Standard JEE Main PYQ Models|Photoelectric Effect — JEE Advanced Multi-Concept Problems|Photoelectric Effect — Graph Interpretation & Slope/Area|Photoelectric Effect — Dimensional & Limiting Case Checks|Photoelectric Effect — NCERT Exemplar & Experimental Cases;Matter Waves:Wave-Particle Duality|de Broglie Wavelength|Wavelength of Accelerated Electron|Davisson-Germer Experiment|Heisenberg Uncertainty Connection|Matter Waves — Standard JEE Main PYQ Models|Matter Waves — JEE Advanced Multi-Concept Problems|Matter Waves — Graph Interpretation & Slope/Area|Matter Waves — Dimensional & Limiting Case Checks|Matter Waves — NCERT Exemplar & Experimental Cases'],
  ['p12_atoms', 12, 'Physics', 'Atoms', 'Rutherford & Bohr Model:Alpha-Particle Scattering|Distance of Closest Approach|Bohr’s Postulates|Radius Velocity & Energy of nth Orbit|Ionization & Excitation Energy|Rutherford & Bohr Model — Standard JEE Main PYQ Models|Rutherford & Bohr Model — JEE Advanced Multi-Concept Problems|Rutherford & Bohr Model — Graph Interpretation & Slope/Area|Rutherford & Bohr Model — Dimensional & Limiting Case Checks|Rutherford & Bohr Model — NCERT Exemplar & Experimental Cases;Atomic Spectra & X-Rays:Hydrogen Line Spectrum (Lyman-Pfund)|Rydberg Formula|de Broglie Explanation of Quantization|Continuous & Characteristic X-Rays|Moseley’s Law|Atomic Spectra & X-Rays — Standard JEE Main PYQ Models|Atomic Spectra & X-Rays — JEE Advanced Multi-Concept Problems|Atomic Spectra & X-Rays — Graph Interpretation & Slope/Area|Atomic Spectra & X-Rays — Dimensional & Limiting Case Checks|Atomic Spectra & X-Rays — NCERT Exemplar & Experimental Cases'],
  ['p12_nuclei', 12, 'Physics', 'Nuclei', 'Nuclear Structure & Binding Energy:Atomic Mass Unit & Composition|Nuclear Size & Density|Mass-Energy Equivalence|Mass Defect & Binding Energy|Binding Energy per Nucleon Curve|Nuclear Structure & Binding Energy — Standard JEE Main PYQ Models|Nuclear Structure & Binding Energy — JEE Advanced Multi-Concept Problems|Nuclear Structure & Binding Energy — Graph Interpretation & Slope/Area|Nuclear Structure & Binding Energy — Dimensional & Limiting Case Checks|Nuclear Structure & Binding Energy — NCERT Exemplar & Experimental Cases;Radioactivity & Nuclear Reactions:Law of Radioactive Decay|Half-Life & Mean Life|Alpha Beta & Gamma Decay|Nuclear Fission & Reactors|Nuclear Fusion & Q-Value|Radioactivity & Nuclear Reactions — Standard JEE Main PYQ Models|Radioactivity & Nuclear Reactions — JEE Advanced Multi-Concept Problems|Radioactivity & Nuclear Reactions — Graph Interpretation & Slope/Area|Radioactivity & Nuclear Reactions — Dimensional & Limiting Case Checks|Radioactivity & Nuclear Reactions — NCERT Exemplar & Experimental Cases'],
  ['p12_semi', 12, 'Physics', 'Semiconductor Electronics', 'Semiconductors & Diodes:Energy Bands|Intrinsic & Extrinsic (p & n type)|p-n Junction & Depletion Layer|Forward & Reverse Bias V-I|Half & Full Wave Rectifiers|Semiconductors & Diodes — Standard JEE Main PYQ Models|Semiconductors & Diodes — JEE Advanced Multi-Concept Problems|Semiconductors & Diodes — Graph Interpretation & Slope/Area|Semiconductors & Diodes — Dimensional & Limiting Case Checks|Semiconductors & Diodes — NCERT Exemplar & Experimental Cases;Special Diodes & Logic Gates:Zener Diode Voltage Regulator|LED Photodiode & Solar Cell|AND OR NOT Gates|NAND & NOR Universal Gates|Boolean Algebra & Truth Tables|Special Diodes & Logic Gates — Standard JEE Main PYQ Models|Special Diodes & Logic Gates — JEE Advanced Multi-Concept Problems|Special Diodes & Logic Gates — Graph Interpretation & Slope/Area|Special Diodes & Logic Gates — Dimensional & Limiting Case Checks|Special Diodes & Logic Gates — NCERT Exemplar & Experimental Cases'],
  ['c11_mole', 11, 'Chemistry', 'Some Basic Concepts (Mole Concept)', 'Stoichiometry & Laws:Laws of Chemical Combination|Atomic & Molecular Masses|Mole Concept & Avogadro Number|Empirical & Molecular Formula|Limiting Reagent & POAC|Stoichiometry & Laws — NCERT Line-by-Line & Intext Examples|Stoichiometry & Laws — Exceptions & Anomalous Trends|Stoichiometry & Laws — JEE Main PYQ Numericals & Trends|Stoichiometry & Laws — JEE Advanced Assertion-Reason & Matrix|Stoichiometry & Laws — Graphical & Comparative Order Questions;Concentration Terms:Molarity (M) & Dilution|Molality (m)|Mole Fraction & Mass %|Normality & Equivalents|Strength & ppm|Concentration Terms — NCERT Line-by-Line & Intext Examples|Concentration Terms — Exceptions & Anomalous Trends|Concentration Terms — JEE Main PYQ Numericals & Trends|Concentration Terms — JEE Advanced Assertion-Reason & Matrix|Concentration Terms — Graphical & Comparative Order Questions'],
  ['c11_atomic', 11, 'Chemistry', 'Structure of Atom', 'Bohr Model & Spectra:Subatomic Particles & Isotopes|Planck’s Quantum Theory|Photoelectric Effect|Bohr’s Model & Radius/Energy|Hydrogen Line Spectrum|Bohr Model & Spectra — NCERT Line-by-Line & Intext Examples|Bohr Model & Spectra — Exceptions & Anomalous Trends|Bohr Model & Spectra — JEE Main PYQ Numericals & Trends|Bohr Model & Spectra — JEE Advanced Assertion-Reason & Matrix|Bohr Model & Spectra — Graphical & Comparative Order Questions;Quantum Mechanical Model:de Broglie Matter Waves|Heisenberg Uncertainty Principle|Quantum Numbers (n, l, m, s)|Shapes of Orbitals & Nodes|Aufbau Pauli & Hund’s Rules|Quantum Mechanical Model — NCERT Line-by-Line & Intext Examples|Quantum Mechanical Model — Exceptions & Anomalous Trends|Quantum Mechanical Model — JEE Main PYQ Numericals & Trends|Quantum Mechanical Model — JEE Advanced Assertion-Reason & Matrix|Quantum Mechanical Model — Graphical & Comparative Order Questions'],
  ['c11_periodic', 11, 'Chemistry', 'Classification & Periodicity', 'Periodic Table & Zeff:Modern Periodic Law|s p d f Block Elements|IUPAC Naming >100|Effective Nuclear Charge (Zeff)|Slater’s Rules|Periodic Table & Zeff — NCERT Line-by-Line & Intext Examples|Periodic Table & Zeff — Exceptions & Anomalous Trends|Periodic Table & Zeff — JEE Main PYQ Numericals & Trends|Periodic Table & Zeff — JEE Advanced Assertion-Reason & Matrix|Periodic Table & Zeff — Graphical & Comparative Order Questions;Periodic Trends:Atomic & Ionic Radii|Ionization Enthalpy & Exceptions|Electron Gain Enthalpy|Electronegativity|Oxides Nature & Diagonal Relationship|Periodic Trends — NCERT Line-by-Line & Intext Examples|Periodic Trends — Exceptions & Anomalous Trends|Periodic Trends — JEE Main PYQ Numericals & Trends|Periodic Trends — JEE Advanced Assertion-Reason & Matrix|Periodic Trends — Graphical & Comparative Order Questions'],
  ['c11_bonding', 11, 'Chemistry', 'Chemical Bonding & Molecular Structure', 'Ionic & Covalent Bonding:Octet Rule & Formal Charge|Lattice Energy & Born-Haber|Fajan’s Rules|Dipole Moment & % Ionic Character|Resonance & Bond Parameters|Ionic & Covalent Bonding — NCERT Line-by-Line & Intext Examples|Ionic & Covalent Bonding — Exceptions & Anomalous Trends|Ionic & Covalent Bonding — JEE Main PYQ Numericals & Trends|Ionic & Covalent Bonding — JEE Advanced Assertion-Reason & Matrix|Ionic & Covalent Bonding — Graphical & Comparative Order Questions;VSEPR, VBT & MOT:VSEPR Theory & Shapes|Valence Bond Theory (VBT)|Hybridization (sp to sp3d2)|Molecular Orbital Theory (MOT)|Hydrogen Bonding & Van der Waals|VSEPR, VBT & MOT — NCERT Line-by-Line & Intext Examples|VSEPR, VBT & MOT — Exceptions & Anomalous Trends|VSEPR, VBT & MOT — JEE Main PYQ Numericals & Trends|VSEPR, VBT & MOT — JEE Advanced Assertion-Reason & Matrix|VSEPR, VBT & MOT — Graphical & Comparative Order Questions'],
  ['c11_thermo', 11, 'Chemistry', 'Chemical Thermodynamics', 'First Law & Enthalpy:System & State Functions|Internal Energy Work & Heat|First Law & Cp-Cv Relation|Enthalpy of Reaction Formation Combustion|Hess’s Law & Bond Enthalpy|First Law & Enthalpy — NCERT Line-by-Line & Intext Examples|First Law & Enthalpy — Exceptions & Anomalous Trends|First Law & Enthalpy — JEE Main PYQ Numericals & Trends|First Law & Enthalpy — JEE Advanced Assertion-Reason & Matrix|First Law & Enthalpy — Graphical & Comparative Order Questions;Entropy & Spontaneity:Second Law & Entropy|Entropy in Phase & Mixing|Gibbs Free Energy (G)|Criteria for Spontaneity & ΔG°=-RTlnK|Third Law of Thermodynamics|Entropy & Spontaneity — NCERT Line-by-Line & Intext Examples|Entropy & Spontaneity — Exceptions & Anomalous Trends|Entropy & Spontaneity — JEE Main PYQ Numericals & Trends|Entropy & Spontaneity — JEE Advanced Assertion-Reason & Matrix|Entropy & Spontaneity — Graphical & Comparative Order Questions'],
  ['c11_chem_eqm', 11, 'Chemistry', 'Chemical Equilibrium', 'Equilibrium Constants:Reversible Reactions & Law of Mass Action|Characteristics of Equilibrium|Kp vs Kc & Δn_g Relation|Reaction Quotient (Q)|Equilibrium in Homogeneous & Heterogeneous Systems|Equilibrium Constants — NCERT Line-by-Line & Intext Examples|Equilibrium Constants — Exceptions & Anomalous Trends|Equilibrium Constants — JEE Main PYQ Numericals & Trends|Equilibrium Constants — JEE Advanced Assertion-Reason & Matrix|Equilibrium Constants — Graphical & Comparative Order Questions;Dissociation & Le Chatelier:Degree of Dissociation (α)|Abnormal Vapour Density|Simultaneous Equilibria|Le Chatelier’s Principle (Conc/Press/Temp)|Thermodynamics of Equilibrium (van’t Hoff)|Dissociation & Le Chatelier — NCERT Line-by-Line & Intext Examples|Dissociation & Le Chatelier — Exceptions & Anomalous Trends|Dissociation & Le Chatelier — JEE Main PYQ Numericals & Trends|Dissociation & Le Chatelier — JEE Advanced Assertion-Reason & Matrix|Dissociation & Le Chatelier — Graphical & Comparative Order Questions'],
  ['c11_ionic_eqm', 11, 'Chemistry', 'Ionic Equilibrium', 'Acids, Bases & pH:Arrhenius Bronsted & Lewis Concepts|Ionic Product of Water (Kw)|Ostwald Dilution Law|pH of Strong & Weak Acids/Bases|Polyprotic Acids & Mixing pH|Acids, Bases & pH — NCERT Line-by-Line & Intext Examples|Acids, Bases & pH — Exceptions & Anomalous Trends|Acids, Bases & pH — JEE Main PYQ Numericals & Trends|Acids, Bases & pH — JEE Advanced Assertion-Reason & Matrix|Acids, Bases & pH — Graphical & Comparative Order Questions;Buffers, Hydrolysis & Ksp:Common Ion Effect|Buffer Solutions & Henderson Eqn|Salt Hydrolysis (All 4 Types)|Solubility Product (Ksp) & Precipitation|Acid-Base Indicators|Buffers, Hydrolysis & Ksp — NCERT Line-by-Line & Intext Examples|Buffers, Hydrolysis & Ksp — Exceptions & Anomalous Trends|Buffers, Hydrolysis & Ksp — JEE Main PYQ Numericals & Trends|Buffers, Hydrolysis & Ksp — JEE Advanced Assertion-Reason & Matrix|Buffers, Hydrolysis & Ksp — Graphical & Comparative Order Questions'],
  ['c11_redox', 11, 'Chemistry', 'Redox Reactions', 'Oxidation Number & Balancing:Classical & Electronic Redox|Oxidation Number Rules|Paradoxical Oxidation States|Disproportionation & Comproportionation|Balancing by Oxidation & Ion-Electron Methods|Oxidation Number & Balancing — NCERT Line-by-Line & Intext Examples|Oxidation Number & Balancing — Exceptions & Anomalous Trends|Oxidation Number & Balancing — JEE Main PYQ Numericals & Trends|Oxidation Number & Balancing — JEE Advanced Assertion-Reason & Matrix|Oxidation Number & Balancing — Graphical & Comparative Order Questions;Equivalents & Titrations:Equivalent Weight in Redox|n-Factor Calculation|Redox Titrations (KMnO4 / K2Cr2O7)|Iodometric & Iodimetric Titrations|Standard Electrode Potential Intro|Equivalents & Titrations — NCERT Line-by-Line & Intext Examples|Equivalents & Titrations — Exceptions & Anomalous Trends|Equivalents & Titrations — JEE Main PYQ Numericals & Trends|Equivalents & Titrations — JEE Advanced Assertion-Reason & Matrix|Equivalents & Titrations — Graphical & Comparative Order Questions'],
  ['c11_pblock11', 11, 'Chemistry', 'p-Block (Group 13 & 14) & Main Group', 'Group 13 (Boron Family):Electronic Config & Oxidation States|Inert Pair Effect|Anomalous Behaviour of Boron|Borax & Boric Acid|Diborane (3c-2e Bond) & Al|Group 13 (Boron Family) — NCERT Line-by-Line & Intext Examples|Group 13 (Boron Family) — Exceptions & Anomalous Trends|Group 13 (Boron Family) — JEE Main PYQ Numericals & Trends|Group 13 (Boron Family) — JEE Advanced Assertion-Reason & Matrix|Group 13 (Boron Family) — Graphical & Comparative Order Questions;Group 14 (Carbon Family):Allotropes of Carbon|Oxides of Carbon (CO & CO2)|Silicones & Silicates|Zeolites & Glass|Lead & Tin Halides|Group 14 (Carbon Family) — NCERT Line-by-Line & Intext Examples|Group 14 (Carbon Family) — Exceptions & Anomalous Trends|Group 14 (Carbon Family) — JEE Main PYQ Numericals & Trends|Group 14 (Carbon Family) — JEE Advanced Assertion-Reason & Matrix|Group 14 (Carbon Family) — Graphical & Comparative Order Questions'],
  ['c11_goc', 11, 'Chemistry', 'General Organic Chemistry (GOC)', 'Nomenclature & Purification:IUPAC Nomenclature|Functional Group Priority|Qualitative Analysis (Lassaigne)|Quantitative Estimation (C,H,N,X,S)|Purification (Distillation/Chromatography)|Nomenclature & Purification — NCERT Line-by-Line & Intext Examples|Nomenclature & Purification — Exceptions & Anomalous Trends|Nomenclature & Purification — JEE Main PYQ Numericals & Trends|Nomenclature & Purification — JEE Advanced Assertion-Reason & Matrix|Nomenclature & Purification — Graphical & Comparative Order Questions;Electronic Effects & Intermediates:Inductive Effect (+I/-I)|Resonance & Mesomeric (+M/-M)|Hyperconjugation & Aromaticity|Carbocations Carbanions & Radicals|Acidity & Basicity Strength|Electronic Effects & Intermediates — NCERT Line-by-Line & Intext Examples|Electronic Effects & Intermediates — Exceptions & Anomalous Trends|Electronic Effects & Intermediates — JEE Main PYQ Numericals & Trends|Electronic Effects & Intermediates — JEE Advanced Assertion-Reason & Matrix|Electronic Effects & Intermediates — Graphical & Comparative Order Questions'],
  ['c11_isomerism', 11, 'Chemistry', 'Isomerism (Structural & Stereo)', 'Structural Isomerism:Chain Isomerism|Position Isomerism|Functional Group Isomerism|Metamerism|Tautomerism (Keto-Enol) & Ring-Chain|Structural Isomerism — NCERT Line-by-Line & Intext Examples|Structural Isomerism — Exceptions & Anomalous Trends|Structural Isomerism — JEE Main PYQ Numericals & Trends|Structural Isomerism — JEE Advanced Assertion-Reason & Matrix|Structural Isomerism — Graphical & Comparative Order Questions;Stereoisomerism:Geometrical (cis-trans & E-Z) Isomerism|Optical Activity & Chirality|R/S Configuration (CIP Rules)|Enantiomers Diastereomers & Meso|Conformations of Ethane & Butane|Stereoisomerism — NCERT Line-by-Line & Intext Examples|Stereoisomerism — Exceptions & Anomalous Trends|Stereoisomerism — JEE Main PYQ Numericals & Trends|Stereoisomerism — JEE Advanced Assertion-Reason & Matrix|Stereoisomerism — Graphical & Comparative Order Questions'],
  ['c11_hydrocarbons', 11, 'Chemistry', 'Hydrocarbons', 'Alkanes & Alkenes:Preparation (Wurtz/Kolbe/Decarboxylation)|Free Radical Halogenation|Saytzeff & Hofmann Elimination|Markovnikov & Peroxide Effect|Ozonolysis & Baeyer’s Test|Alkanes & Alkenes — NCERT Line-by-Line & Intext Examples|Alkanes & Alkenes — Exceptions & Anomalous Trends|Alkanes & Alkenes — JEE Main PYQ Numericals & Trends|Alkanes & Alkenes — JEE Advanced Assertion-Reason & Matrix|Alkanes & Alkenes — Graphical & Comparative Order Questions;Alkynes & Aromatics:Acidic Character of Alkynes|Lindlar & Birch Reduction|Kucherov Hydration|Huckel Aromaticity|Electrophilic Substitution in Benzene|Alkynes & Aromatics — NCERT Line-by-Line & Intext Examples|Alkynes & Aromatics — Exceptions & Anomalous Trends|Alkynes & Aromatics — JEE Main PYQ Numericals & Trends|Alkynes & Aromatics — JEE Advanced Assertion-Reason & Matrix|Alkynes & Aromatics — Graphical & Comparative Order Questions'],
  ['c12_solutions', 12, 'Chemistry', 'Solutions', 'Vapour Pressure & Laws:Concentration Terms|Solubility & Henry’s Law|Raoult’s Law (Volatile & Non-Volatile)|Ideal vs Non-Ideal Solutions|Azeotropes|Vapour Pressure & Laws — NCERT Line-by-Line & Intext Examples|Vapour Pressure & Laws — Exceptions & Anomalous Trends|Vapour Pressure & Laws — JEE Main PYQ Numericals & Trends|Vapour Pressure & Laws — JEE Advanced Assertion-Reason & Matrix|Vapour Pressure & Laws — Graphical & Comparative Order Questions;Colligative Properties:Relative Lowering of VP|Elevation in Boiling Point (ΔTb)|Depression in Freezing Point (ΔTf)|Osmotic Pressure|van’t Hoff Factor (i) & Abnormal Mass|Colligative Properties — NCERT Line-by-Line & Intext Examples|Colligative Properties — Exceptions & Anomalous Trends|Colligative Properties — JEE Main PYQ Numericals & Trends|Colligative Properties — JEE Advanced Assertion-Reason & Matrix|Colligative Properties — Graphical & Comparative Order Questions'],
  ['c12_electrochem', 12, 'Chemistry', 'Electrochemistry', 'Galvanic Cells & Nernst:Galvanic Cells & Salt Bridge|Standard Electrode Potential & SHE|Electrochemical Series|Nernst Equation & EMF|Gibbs Energy & Concentration Cells|Galvanic Cells & Nernst — NCERT Line-by-Line & Intext Examples|Galvanic Cells & Nernst — Exceptions & Anomalous Trends|Galvanic Cells & Nernst — JEE Main PYQ Numericals & Trends|Galvanic Cells & Nernst — JEE Advanced Assertion-Reason & Matrix|Galvanic Cells & Nernst — Graphical & Comparative Order Questions;Conductance & Electrolysis:Conductance & Molar Conductivity|Kohlrausch’s Law|Faraday’s 1st & 2nd Laws|Products of Electrolysis|Batteries Fuel Cells & Corrosion|Conductance & Electrolysis — NCERT Line-by-Line & Intext Examples|Conductance & Electrolysis — Exceptions & Anomalous Trends|Conductance & Electrolysis — JEE Main PYQ Numericals & Trends|Conductance & Electrolysis — JEE Advanced Assertion-Reason & Matrix|Conductance & Electrolysis — Graphical & Comparative Order Questions'],
  ['c12_kinetics', 12, 'Chemistry', 'Chemical Kinetics', 'Rate & Integrated Laws:Average vs Instantaneous Rate|Rate Law & Order vs Molecularity|Zero Order Integrated Eqn & t1/2|First Order Integrated Eqn & t1/2|Pseudo First-Order Reactions|Rate & Integrated Laws — NCERT Line-by-Line & Intext Examples|Rate & Integrated Laws — Exceptions & Anomalous Trends|Rate & Integrated Laws — JEE Main PYQ Numericals & Trends|Rate & Integrated Laws — JEE Advanced Assertion-Reason & Matrix|Rate & Integrated Laws — Graphical & Comparative Order Questions;Temperature & Mechanisms:Graphical Analysis of Orders|Arrhenius Equation & Activation Energy|Effect of Catalyst|Collision Theory|Parallel & Sequential Reactions|Temperature & Mechanisms — NCERT Line-by-Line & Intext Examples|Temperature & Mechanisms — Exceptions & Anomalous Trends|Temperature & Mechanisms — JEE Main PYQ Numericals & Trends|Temperature & Mechanisms — JEE Advanced Assertion-Reason & Matrix|Temperature & Mechanisms — Graphical & Comparative Order Questions'],
  ['c12_pblock12', 12, 'Chemistry', 'p-Block Elements (Groups 15–18)', 'Groups 15 & 16:Group 15 Hydrides Halides & Oxides|Ammonia & Nitric Acid|Oxoacids of Phosphorus|Group 16 Dioxygen Ozone & SO2|Sulfuric Acid & Oxoacids of Sulfur|Groups 15 & 16 — NCERT Line-by-Line & Intext Examples|Groups 15 & 16 — Exceptions & Anomalous Trends|Groups 15 & 16 — JEE Main PYQ Numericals & Trends|Groups 15 & 16 — JEE Advanced Assertion-Reason & Matrix|Groups 15 & 16 — Graphical & Comparative Order Questions;Groups 17 & 18:Halogens & Reactivity Trends|Hydrogen Halides & Oxoacids|Interhalogen Compounds|Noble Gas Trends & Reactivity|Xenon Fluorides & Oxides (XeF2/4/6, XeO3)|Groups 17 & 18 — NCERT Line-by-Line & Intext Examples|Groups 17 & 18 — Exceptions & Anomalous Trends|Groups 17 & 18 — JEE Main PYQ Numericals & Trends|Groups 17 & 18 — JEE Advanced Assertion-Reason & Matrix|Groups 17 & 18 — Graphical & Comparative Order Questions'],
  ['c12_df_block', 12, 'Chemistry', 'd & f-Block Elements', 'Transition Elements (d-Block):Electronic Configurations & Exceptions|Atomic/Ionic Radii & Enthalpies|Variable Oxidation States|Magnetic Moment (Spin-Only) & Colour|Catalytic Alloy & Interstitial Compounds|Transition Elements (d-Block) — NCERT Line-by-Line & Intext Examples|Transition Elements (d-Block) — Exceptions & Anomalous Trends|Transition Elements (d-Block) — JEE Main PYQ Numericals & Trends|Transition Elements (d-Block) — JEE Advanced Assertion-Reason & Matrix|Transition Elements (d-Block) — Graphical & Comparative Order Questions;Compounds & f-Block:K2Cr2O7 Preparation & Oxidizing|KMnO4 Preparation & Oxidizing|Lanthanoid Series & Contraction|Consequences of Lanthanoid Contraction|Actinoids & Comparison with Lanthanoids|Compounds & f-Block — NCERT Line-by-Line & Intext Examples|Compounds & f-Block — Exceptions & Anomalous Trends|Compounds & f-Block — JEE Main PYQ Numericals & Trends|Compounds & f-Block — JEE Advanced Assertion-Reason & Matrix|Compounds & f-Block — Graphical & Comparative Order Questions'],
  ['c12_coord', 12, 'Chemistry', 'Coordination Compounds', 'Nomenclature & Isomerism:Werner’s Coordination Theory|Double Salts vs Complexes|Ligands & Denticity|IUPAC Naming|Structural & Stereoisomerism|Nomenclature & Isomerism — NCERT Line-by-Line & Intext Examples|Nomenclature & Isomerism — Exceptions & Anomalous Trends|Nomenclature & Isomerism — JEE Main PYQ Numericals & Trends|Nomenclature & Isomerism — JEE Advanced Assertion-Reason & Matrix|Nomenclature & Isomerism — Graphical & Comparative Order Questions;Bonding & Applications:Valence Bond Theory (VBT)|Crystal Field Theory (Octahedral/Tetrahedral)|Spectrochemical Series|Colour & Stability|Metal Carbonyls & Synergic Bonding|Bonding & Applications — NCERT Line-by-Line & Intext Examples|Bonding & Applications — Exceptions & Anomalous Trends|Bonding & Applications — JEE Main PYQ Numericals & Trends|Bonding & Applications — JEE Advanced Assertion-Reason & Matrix|Bonding & Applications — Graphical & Comparative Order Questions'],
  ['c12_halo', 12, 'Chemistry', 'Haloalkanes & Haloarenes', 'Preparation & Properties:Classification & C-X Bond|Preparation from Alcohols & Alkenes|Finkelstein & Swarts Reactions|Hunsdiecker Reaction|Physical Properties & Dipole Moment|Preparation & Properties — NCERT Line-by-Line & Intext Examples|Preparation & Properties — Exceptions & Anomalous Trends|Preparation & Properties — JEE Main PYQ Numericals & Trends|Preparation & Properties — JEE Advanced Assertion-Reason & Matrix|Preparation & Properties — Graphical & Comparative Order Questions;Mechanisms & Reactions:SN2 Mechanism & Inversion|SN1 Mechanism & Racemization|E1 vs E2 Elimination|Grignard & Wurtz-Fittig|Nucleophilic Substitution in Haloarenes|Mechanisms & Reactions — NCERT Line-by-Line & Intext Examples|Mechanisms & Reactions — Exceptions & Anomalous Trends|Mechanisms & Reactions — JEE Main PYQ Numericals & Trends|Mechanisms & Reactions — JEE Advanced Assertion-Reason & Matrix|Mechanisms & Reactions — Graphical & Comparative Order Questions'],
  ['c12_alcohol', 12, 'Chemistry', 'Alcohols, Phenols & Ethers', 'Alcohols:Preparation by Reduction & Grignard|Hydroboration & Oxymercuration|Lucas & Victor Meyer Tests|Dehydration & Oxidation (PCC/KMnO4)|Acidic Character & Esterification|Alcohols — NCERT Line-by-Line & Intext Examples|Alcohols — Exceptions & Anomalous Trends|Alcohols — JEE Main PYQ Numericals & Trends|Alcohols — JEE Advanced Assertion-Reason & Matrix|Alcohols — Graphical & Comparative Order Questions;Phenols & Ethers:Preparation of Phenols|Acidity of Substituted Phenols|Reimer-Tiemann & Kolbe’s Reaction|Williamson Ether Synthesis|Cleavage of Ethers with HI|Phenols & Ethers — NCERT Line-by-Line & Intext Examples|Phenols & Ethers — Exceptions & Anomalous Trends|Phenols & Ethers — JEE Main PYQ Numericals & Trends|Phenols & Ethers — JEE Advanced Assertion-Reason & Matrix|Phenols & Ethers — Graphical & Comparative Order Questions'],
  ['c12_carbonyl', 12, 'Chemistry', 'Aldehydes, Ketones & Carboxylic Acids', 'Aldehydes & Ketones:Rosenmund Stephen & Etard|Nucleophilic Addition|Clemmensen & Wolff-Kishner|Tollens Fehling & Iodoform Tests|Aldol & Cannizzaro Reactions|Aldehydes & Ketones — NCERT Line-by-Line & Intext Examples|Aldehydes & Ketones — Exceptions & Anomalous Trends|Aldehydes & Ketones — JEE Main PYQ Numericals & Trends|Aldehydes & Ketones — JEE Advanced Assertion-Reason & Matrix|Aldehydes & Ketones — Graphical & Comparative Order Questions;Carboxylic Acids:Preparation from Nitriles & Grignard|Acidity of Substituted Acids|HVZ Reaction|Decarboxylation|Esterification & Acid Derivatives|Carboxylic Acids — NCERT Line-by-Line & Intext Examples|Carboxylic Acids — Exceptions & Anomalous Trends|Carboxylic Acids — JEE Main PYQ Numericals & Trends|Carboxylic Acids — JEE Advanced Assertion-Reason & Matrix|Carboxylic Acids — Graphical & Comparative Order Questions'],
  ['c12_amines', 12, 'Chemistry', 'Amines & Diazonium Salts', 'Preparation & Basicity:Classification & Structure|Reduction of Nitro & Nitriles|Gabriel Phthalimide & Hoffmann Bromamide|Basicity in Gas & Aqueous Phase|Acylation & Alkylation|Preparation & Basicity — NCERT Line-by-Line & Intext Examples|Preparation & Basicity — Exceptions & Anomalous Trends|Preparation & Basicity — JEE Main PYQ Numericals & Trends|Preparation & Basicity — JEE Advanced Assertion-Reason & Matrix|Preparation & Basicity — Graphical & Comparative Order Questions;Reactions & Diazonium:Carbylamine Reaction|Hinsberg Test (1°/2°/3°)|Electrophilic Substitution in Aniline|Diazonium Salts & Sandmeyer/Gattermann|Coupling Reactions (Azo Dyes)|Reactions & Diazonium — NCERT Line-by-Line & Intext Examples|Reactions & Diazonium — Exceptions & Anomalous Trends|Reactions & Diazonium — JEE Main PYQ Numericals & Trends|Reactions & Diazonium — JEE Advanced Assertion-Reason & Matrix|Reactions & Diazonium — Graphical & Comparative Order Questions'],
  ['c12_bio', 12, 'Chemistry', 'Biomolecules', 'Carbohydrates:Classification (Mono/Di/Polysaccharides)|Glucose Open & Cyclic Structure|Reactions of Glucose & Fructose|Disaccharides (Sucrose/Maltose/Lactose)|Starch Cellulose & Glycogen|Carbohydrates — NCERT Line-by-Line & Intext Examples|Carbohydrates — Exceptions & Anomalous Trends|Carbohydrates — JEE Main PYQ Numericals & Trends|Carbohydrates — JEE Advanced Assertion-Reason & Matrix|Carbohydrates — Graphical & Comparative Order Questions;Proteins, Vitamins & Nucleic Acids:Amino Acids & Zwitterion|Peptide Bond & Protein Structure|Denaturation & Enzymes|Vitamins (Fat & Water Soluble)|DNA & RNA Structure|Proteins, Vitamins & Nucleic Acids — NCERT Line-by-Line & Intext Examples|Proteins, Vitamins & Nucleic Acids — Exceptions & Anomalous Trends|Proteins, Vitamins & Nucleic Acids — JEE Main PYQ Numericals & Trends|Proteins, Vitamins & Nucleic Acids — JEE Advanced Assertion-Reason & Matrix|Proteins, Vitamins & Nucleic Acids — Graphical & Comparative Order Questions'],
  ['m11_sets', 11, 'Maths', 'Sets', 'Set Representation & Operations:Roster & Set-Builder Form|Types of Sets & Subsets|Power Set & Universal Set|Venn Diagrams|Union Intersection & Difference|Set Representation & Operations — Standard Formulas & Identities|Set Representation & Operations — Graphical & Geometrical Interpretation|Set Representation & Operations — JEE Main PYQ Pattern Drills|Set Representation & Operations — JEE Advanced Challenging & Multi-Concept|Set Representation & Operations — Domain Range & Boundary Cases;Set Algebra & Counting:Symmetric Difference (AΔB)|Complement of a Set|De Morgan’s Laws|Distributive & Absorption Laws|Cardinal Number Formulas (2 & 3 Sets)|Set Algebra & Counting — Standard Formulas & Identities|Set Algebra & Counting — Graphical & Geometrical Interpretation|Set Algebra & Counting — JEE Main PYQ Pattern Drills|Set Algebra & Counting — JEE Advanced Challenging & Multi-Concept|Set Algebra & Counting — Domain Range & Boundary Cases'],
  ['m11_rel_func11', 11, 'Maths', 'Relations & Functions (Class 11)', 'Relations & Basic Functions:Cartesian Product of Sets|Domain Co-domain & Range of Relation|Types of Relations Intro|Definition of Function & Vertical Line Test|Algebra of Real Functions|Relations & Basic Functions — Standard Formulas & Identities|Relations & Basic Functions — Graphical & Geometrical Interpretation|Relations & Basic Functions — JEE Main PYQ Pattern Drills|Relations & Basic Functions — JEE Advanced Challenging & Multi-Concept|Relations & Basic Functions — Domain Range & Boundary Cases;Standard Functions & Graphs:Polynomial & Rational Functions|Modulus & Signum Functions|Greatest Integer (GIF) & Fractional Part|Exponential & Logarithmic Functions|Logarithmic & Modulus Inequalities|Standard Functions & Graphs — Standard Formulas & Identities|Standard Functions & Graphs — Graphical & Geometrical Interpretation|Standard Functions & Graphs — JEE Main PYQ Pattern Drills|Standard Functions & Graphs — JEE Advanced Challenging & Multi-Concept|Standard Functions & Graphs — Domain Range & Boundary Cases'],
  ['m11_trig', 11, 'Maths', 'Trigonometric Functions & Equations', 'Identities & Graphs:Radian & Degree Measure|Graphs of Trig Functions|Compound Angles (A±B)|Transformation Formulas (C-D)|Multiple & Submultiple Angles|Identities & Graphs — Standard Formulas & Identities|Identities & Graphs — Graphical & Geometrical Interpretation|Identities & Graphs — JEE Main PYQ Pattern Drills|Identities & Graphs — JEE Advanced Challenging & Multi-Concept|Identities & Graphs — Domain Range & Boundary Cases;Equations & Triangles:Principal & General Solutions|Equations a cos x + b sin x = c|Sine & Cosine Rules|Projection & Half-Angle Formulas|Heights & Distances|Equations & Triangles — Standard Formulas & Identities|Equations & Triangles — Graphical & Geometrical Interpretation|Equations & Triangles — JEE Main PYQ Pattern Drills|Equations & Triangles — JEE Advanced Challenging & Multi-Concept|Equations & Triangles — Domain Range & Boundary Cases'],
  ['m11_complex', 11, 'Maths', 'Complex Numbers', 'Algebra & Argand Plane:Integral Powers of i|Conjugate & Properties|Modulus & Triangle Inequality|Argument & Principal Value|Polar & Euler Form|Algebra & Argand Plane — Standard Formulas & Identities|Algebra & Argand Plane — Graphical & Geometrical Interpretation|Algebra & Argand Plane — JEE Main PYQ Pattern Drills|Algebra & Argand Plane — JEE Advanced Challenging & Multi-Concept|Algebra & Argand Plane — Domain Range & Boundary Cases;Roots & Geometry:De Moivre’s Theorem|Cube Roots of Unity (1, ω, ω²)|nth Roots of Unity|Rotation Theorem (Coni Method)|Locus Line & Circle in Argand Plane|Roots & Geometry — Standard Formulas & Identities|Roots & Geometry — Graphical & Geometrical Interpretation|Roots & Geometry — JEE Main PYQ Pattern Drills|Roots & Geometry — JEE Advanced Challenging & Multi-Concept|Roots & Geometry — Domain Range & Boundary Cases'],
  ['m11_quad', 11, 'Maths', 'Quadratic Equations & Inequalities', 'Roots & Coefficients:Discriminant & Nature of Roots|Sum & Product of Roots|Symmetric Functions of Roots|Formation of Quadratic Eqn|Graph & Sign of Quadratic Expression|Roots & Coefficients — Standard Formulas & Identities|Roots & Coefficients — Graphical & Geometrical Interpretation|Roots & Coefficients — JEE Main PYQ Pattern Drills|Roots & Coefficients — JEE Advanced Challenging & Multi-Concept|Roots & Coefficients — Domain Range & Boundary Cases;Advanced Theory:Range of Quadratic & Rational Functions|Location of Roots (All Cases)|Common Roots (One & Both)|Theory of Higher Degree Equations|Wavy Curve & Modulus Inequalities|Advanced Theory — Standard Formulas & Identities|Advanced Theory — Graphical & Geometrical Interpretation|Advanced Theory — JEE Main PYQ Pattern Drills|Advanced Theory — JEE Advanced Challenging & Multi-Concept|Advanced Theory — Domain Range & Boundary Cases'],
  ['m11_pnc', 11, 'Maths', 'Permutations & Combinations (P&C)', 'Counting & Permutations:Fundamental Principle of Counting|Factorial & Exponent of Prime in n!|nPr & Permutations with Repetition|Permutations with Identical Objects|Rank of Word & Circular Permutations|Counting & Permutations — Standard Formulas & Identities|Counting & Permutations — Graphical & Geometrical Interpretation|Counting & Permutations — JEE Main PYQ Pattern Drills|Counting & Permutations — JEE Advanced Challenging & Multi-Concept|Counting & Permutations — Domain Range & Boundary Cases;Combinations & Distribution:nCr Properties & Pascal Identity|Selection from Identical & Distinct Objects|Division into Groups|Beggar’s Method (Integral Solutions)|Derangements & Inclusion-Exclusion|Combinations & Distribution — Standard Formulas & Identities|Combinations & Distribution — Graphical & Geometrical Interpretation|Combinations & Distribution — JEE Main PYQ Pattern Drills|Combinations & Distribution — JEE Advanced Challenging & Multi-Concept|Combinations & Distribution — Domain Range & Boundary Cases'],
  ['m11_binom', 11, 'Maths', 'Binomial Theorem', 'Expansion & Terms:Binomial Theorem for Positive Index|General Term (Tr+1)|Middle Term(s)|Term Independent of x|Numerically Greatest Term|Expansion & Terms — Standard Formulas & Identities|Expansion & Terms — Graphical & Geometrical Interpretation|Expansion & Terms — JEE Main PYQ Pattern Drills|Expansion & Terms — JEE Advanced Challenging & Multi-Concept|Expansion & Terms — Domain Range & Boundary Cases;Identities & Extensions:Properties of Binomial Coefficients|Sum of Series via Calculus|Multinomial Theorem|Remainder & Divisibility Problems|Binomial Theorem for Any Index|Identities & Extensions — Standard Formulas & Identities|Identities & Extensions — Graphical & Geometrical Interpretation|Identities & Extensions — JEE Main PYQ Pattern Drills|Identities & Extensions — JEE Advanced Challenging & Multi-Concept|Identities & Extensions — Domain Range & Boundary Cases'],
  ['m11_seq', 11, 'Maths', 'Sequences & Series', 'Progressions & Means:Arithmetic Progression (AP)|Geometric Progression (GP) & Infinite GP|Harmonic Progression (HP)|AM GM & HM Means|Insertion of n Means|Progressions & Means — Standard Formulas & Identities|Progressions & Means — Graphical & Geometrical Interpretation|Progressions & Means — JEE Main PYQ Pattern Drills|Progressions & Means — JEE Advanced Challenging & Multi-Concept|Progressions & Means — Domain Range & Boundary Cases;Inequalities & Special Series:Relation AM ≥ GM ≥ HM|Arithmetic-Geometric Progression (AGP)|Sigma Notations (Σn, Σn², Σn³)|Method of Differences|Telescoping Series & V-n Method|Inequalities & Special Series — Standard Formulas & Identities|Inequalities & Special Series — Graphical & Geometrical Interpretation|Inequalities & Special Series — JEE Main PYQ Pattern Drills|Inequalities & Special Series — JEE Advanced Challenging & Multi-Concept|Inequalities & Special Series — Domain Range & Boundary Cases'],
  ['m11_lines', 11, 'Maths', 'Straight Lines', 'Equations & Centres:Distance & Section Formula|Centres of Triangle|Locus Problems|Slope & All Forms of Line|Angle Between Two Lines|Equations & Centres — Standard Formulas & Identities|Equations & Centres — Graphical & Geometrical Interpretation|Equations & Centres — JEE Main PYQ Pattern Drills|Equations & Centres — JEE Advanced Challenging & Multi-Concept|Equations & Centres — Domain Range & Boundary Cases;Distance & Family of Lines:Perpendicular Distance from Point|Distance Between Parallel Lines|Image & Foot of Perpendicular|Angle Bisectors (Acute/Obtuse)|Concurrency & Family of Lines|Distance & Family of Lines — Standard Formulas & Identities|Distance & Family of Lines — Graphical & Geometrical Interpretation|Distance & Family of Lines — JEE Main PYQ Pattern Drills|Distance & Family of Lines — JEE Advanced Challenging & Multi-Concept|Distance & Family of Lines — Domain Range & Boundary Cases'],
  ['m11_circles', 11, 'Maths', 'Circles', 'Equations & Intercepts:Standard & General Equation|Diameter & Parametric Form|Intercepts on Coordinate Axes|Position of Point wrt Circle|Line & Circle Intersection|Equations & Intercepts — Standard Formulas & Identities|Equations & Intercepts — Graphical & Geometrical Interpretation|Equations & Intercepts — JEE Main PYQ Pattern Drills|Equations & Intercepts — JEE Advanced Challenging & Multi-Concept|Equations & Intercepts — Domain Range & Boundary Cases;Tangents, Normals & Systems:Condition of Tangency|Length of Tangent & Power of Point|Chord of Contact & Midpoint Chord|Director Circle & Orthogonality|Radical Axis & Family of Circles|Tangents, Normals & Systems — Standard Formulas & Identities|Tangents, Normals & Systems — Graphical & Geometrical Interpretation|Tangents, Normals & Systems — JEE Main PYQ Pattern Drills|Tangents, Normals & Systems — JEE Advanced Challenging & Multi-Concept|Tangents, Normals & Systems — Domain Range & Boundary Cases'],
  ['m11_parabola', 11, 'Maths', 'Parabola', 'Standard Forms & Chords:Definition Focus & Directrix|Standard Equations (4 Orientations)|Shifted Parabola & Latus Rectum|Parametric Form (at², 2at)|Focal Chord & Properties|Standard Forms & Chords — Standard Formulas & Identities|Standard Forms & Chords — Graphical & Geometrical Interpretation|Standard Forms & Chords — JEE Main PYQ Pattern Drills|Standard Forms & Chords — JEE Advanced Challenging & Multi-Concept|Standard Forms & Chords — Domain Range & Boundary Cases;Tangents & Normals:Tangent in Slope Parametric & Point Form|Normal in Slope Parametric & Point Form|Co-normal Points|Chord of Contact & Subtangent|Reflection Property of Parabola|Tangents & Normals — Standard Formulas & Identities|Tangents & Normals — Graphical & Geometrical Interpretation|Tangents & Normals — JEE Main PYQ Pattern Drills|Tangents & Normals — JEE Advanced Challenging & Multi-Concept|Tangents & Normals — Domain Range & Boundary Cases'],
  ['m11_ellipse', 11, 'Maths', 'Ellipse', 'Standard Forms & Eccentricity:Definition & Standard Equations|Horizontal vs Vertical Ellipse|Eccentricity Focus & Directrix|Focal Distances & Latus Rectum|Auxiliary Circle & Eccentric Angle|Standard Forms & Eccentricity — Standard Formulas & Identities|Standard Forms & Eccentricity — Graphical & Geometrical Interpretation|Standard Forms & Eccentricity — JEE Main PYQ Pattern Drills|Standard Forms & Eccentricity — JEE Advanced Challenging & Multi-Concept|Standard Forms & Eccentricity — Domain Range & Boundary Cases;Tangents, Normals & Properties:Position of Point & Line|Equations of Tangent & Normal|Director Circle|Diameter & Conjugate Diameters|Reflection Property of Ellipse|Tangents, Normals & Properties — Standard Formulas & Identities|Tangents, Normals & Properties — Graphical & Geometrical Interpretation|Tangents, Normals & Properties — JEE Main PYQ Pattern Drills|Tangents, Normals & Properties — JEE Advanced Challenging & Multi-Concept|Tangents, Normals & Properties — Domain Range & Boundary Cases'],
  ['m11_hyperbola', 11, 'Maths', 'Hyperbola', 'Standard Forms & Asymptotes:Definition & Standard Equation|Conjugate Hyperbola|Eccentricity Focus & Latus Rectum|Parametric Form (a secθ, b tanθ)|Asymptotes & Angle Between Them|Standard Forms & Asymptotes — Standard Formulas & Identities|Standard Forms & Asymptotes — Graphical & Geometrical Interpretation|Standard Forms & Asymptotes — JEE Main PYQ Pattern Drills|Standard Forms & Asymptotes — JEE Advanced Challenging & Multi-Concept|Standard Forms & Asymptotes — Domain Range & Boundary Cases;Rectangular Hyperbola & Tangents:Rectangular Hyperbola (xy = c²)|Equations of Tangent & Normal|Director Circle|Chord of Contact & Midpoint Chord|Reflection Property of Hyperbola|Rectangular Hyperbola & Tangents — Standard Formulas & Identities|Rectangular Hyperbola & Tangents — Graphical & Geometrical Interpretation|Rectangular Hyperbola & Tangents — JEE Main PYQ Pattern Drills|Rectangular Hyperbola & Tangents — JEE Advanced Challenging & Multi-Concept|Rectangular Hyperbola & Tangents — Domain Range & Boundary Cases'],
  ['m11_limits', 11, 'Maths', 'Limits & Derivatives Intro', 'Limits:Indeterminate Forms|Algebraic & Rationalization Limits|Trigonometric Limits|Exponential & Logarithmic Limits|Expansion L’Hospital & Sandwich|Limits — Standard Formulas & Identities|Limits — Graphical & Geometrical Interpretation|Limits — JEE Main PYQ Pattern Drills|Limits — JEE Advanced Challenging & Multi-Concept|Limits — Domain Range & Boundary Cases;Derivatives Intro:Derivative from First Principle|Left & Right Hand Derivatives|Algebra of Derivatives|Derivatives of Polynomials & Trig|Chain Rule Basics|Derivatives Intro — Standard Formulas & Identities|Derivatives Intro — Graphical & Geometrical Interpretation|Derivatives Intro — JEE Main PYQ Pattern Drills|Derivatives Intro — JEE Advanced Challenging & Multi-Concept|Derivatives Intro — Domain Range & Boundary Cases'],
  ['m11_stats', 11, 'Maths', 'Statistics', 'Measures of Central Tendency:Mean (Direct/Assumed/Step-Deviation)|Combined Mean|Weighted Mean|Median (Ungrouped & Grouped)|Mode & Empirical Relation|Measures of Central Tendency — Standard Formulas & Identities|Measures of Central Tendency — Graphical & Geometrical Interpretation|Measures of Central Tendency — JEE Main PYQ Pattern Drills|Measures of Central Tendency — JEE Advanced Challenging & Multi-Concept|Measures of Central Tendency — Domain Range & Boundary Cases;Measures of Dispersion:Mean Deviation about Mean|Mean Deviation about Median|Variance & Standard Deviation|Combined Variance & Change of Scale|Coefficient of Variation|Measures of Dispersion — Standard Formulas & Identities|Measures of Dispersion — Graphical & Geometrical Interpretation|Measures of Dispersion — JEE Main PYQ Pattern Drills|Measures of Dispersion — JEE Advanced Challenging & Multi-Concept|Measures of Dispersion — Domain Range & Boundary Cases'],
  ['m11_prob11', 11, 'Maths', 'Probability (Class 11)', 'Random Experiments & Events:Sample Space & Outcomes|Types of Events (Simple/Compound)|Mutually Exclusive & Exhaustive|Algebra of Events (Union/Intersection)|Venn Diagram Representation|Random Experiments & Events — Standard Formulas & Identities|Random Experiments & Events — Graphical & Geometrical Interpretation|Random Experiments & Events — JEE Main PYQ Pattern Drills|Random Experiments & Events — JEE Advanced Challenging & Multi-Concept|Random Experiments & Events — Domain Range & Boundary Cases;Axiomatic Probability:Classical Definition of Probability|Axiomatic Approach|Probability of Union (Addition Theorem)|Complement & Equally Likely Events|Odds in Favour & Odds Against|Axiomatic Probability — Standard Formulas & Identities|Axiomatic Probability — Graphical & Geometrical Interpretation|Axiomatic Probability — JEE Main PYQ Pattern Drills|Axiomatic Probability — JEE Advanced Challenging & Multi-Concept|Axiomatic Probability — Domain Range & Boundary Cases'],
  ['m12_rel_func12', 12, 'Maths', 'Relations & Functions (Class 12)', 'Types of Relations:Empty & Universal Relations|Reflexive Symmetric & Transitive|Equivalence Relations|Equivalence Classes|Number of Relations|Types of Relations — Standard Formulas & Identities|Types of Relations — Graphical & Geometrical Interpretation|Types of Relations — JEE Main PYQ Pattern Drills|Types of Relations — JEE Advanced Challenging & Multi-Concept|Types of Relations — Domain Range & Boundary Cases;Mappings & Composition:One-One (Injective) Functions|Onto (Surjective) Functions|Bijective & Number of Functions|Composition of Functions (fog/gof)|Invertible & Functional Equations|Mappings & Composition — Standard Formulas & Identities|Mappings & Composition — Graphical & Geometrical Interpretation|Mappings & Composition — JEE Main PYQ Pattern Drills|Mappings & Composition — JEE Advanced Challenging & Multi-Concept|Mappings & Composition — Domain Range & Boundary Cases'],
  ['m12_itf', 12, 'Maths', 'Inverse Trigonometric Functions (ITF)', 'Domains & Principal Values:Domain & Range of All 6 ITF|Principal Value Branches|Graphs of sin⁻¹x cos⁻¹x tan⁻¹x|Self-Adjusting Properties sin⁻¹(sin x)|Complementary Identities|Domains & Principal Values — Standard Formulas & Identities|Domains & Principal Values — Graphical & Geometrical Interpretation|Domains & Principal Values — JEE Main PYQ Pattern Drills|Domains & Principal Values — JEE Advanced Challenging & Multi-Concept|Domains & Principal Values — Domain Range & Boundary Cases;Identities & Equations:Negative Argument Properties|Sum & Difference (tan⁻¹x ± tan⁻¹y)|Multiple Angle ITF (2tan⁻¹x)|Conversion Between ITF|Solving ITF Equations & Series|Identities & Equations — Standard Formulas & Identities|Identities & Equations — Graphical & Geometrical Interpretation|Identities & Equations — JEE Main PYQ Pattern Drills|Identities & Equations — JEE Advanced Challenging & Multi-Concept|Identities & Equations — Domain Range & Boundary Cases'],
  ['m12_matrices', 12, 'Maths', 'Matrices', 'Types & Algebra:Order & Types of Matrices|Equality & Addition|Matrix Multiplication & Properties|Trace of Matrix|Transpose & Symmetric/Skew-Symmetric|Types & Algebra — Standard Formulas & Identities|Types & Algebra — Graphical & Geometrical Interpretation|Types & Algebra — JEE Main PYQ Pattern Drills|Types & Algebra — JEE Advanced Challenging & Multi-Concept|Types & Algebra — Domain Range & Boundary Cases;Adjoint, Inverse & Equations:Adjoint of Square Matrix|Inverse of Matrix|Orthogonal Idempotent Nilpotent|Characteristic Equation & Cayley-Hamilton|Elementary Transformations|Adjoint, Inverse & Equations — Standard Formulas & Identities|Adjoint, Inverse & Equations — Graphical & Geometrical Interpretation|Adjoint, Inverse & Equations — JEE Main PYQ Pattern Drills|Adjoint, Inverse & Equations — JEE Advanced Challenging & Multi-Concept|Adjoint, Inverse & Equations — Domain Range & Boundary Cases'],
  ['m12_det', 12, 'Maths', 'Determinants', 'Evaluation & Properties:Determinant of Order 2 & 3|Minors & Cofactors|Properties of Determinants|Factor Theorem in Determinants|Product of Two Determinants|Evaluation & Properties — Standard Formulas & Identities|Evaluation & Properties — Graphical & Geometrical Interpretation|Evaluation & Properties — JEE Main PYQ Pattern Drills|Evaluation & Properties — JEE Advanced Challenging & Multi-Concept|Evaluation & Properties — Domain Range & Boundary Cases;Applications & Linear Systems:Area of Triangle & Collinearity|Differentiation of Determinants|Cramer’s Rule|Consistency of System (AX=B)|Homogeneous System & Adjoint Identities|Applications & Linear Systems — Standard Formulas & Identities|Applications & Linear Systems — Graphical & Geometrical Interpretation|Applications & Linear Systems — JEE Main PYQ Pattern Drills|Applications & Linear Systems — JEE Advanced Challenging & Multi-Concept|Applications & Linear Systems — Domain Range & Boundary Cases'],
  ['m12_cont_diff', 12, 'Maths', 'Continuity & Differentiability', 'Continuity:Continuity at a Point|Continuity in an Interval|Types of Discontinuity|Intermediate Value Theorem|Continuity of Composite Functions|Continuity — Standard Formulas & Identities|Continuity — Graphical & Geometrical Interpretation|Continuity — JEE Main PYQ Pattern Drills|Continuity — JEE Advanced Challenging & Multi-Concept|Continuity — Domain Range & Boundary Cases;Differentiability & Differentiation:LHD & RHD at a Point|Relation Continuity & Differentiability|Chain Implicit & Logarithmic|Parametric & Inverse Differentiation|Higher-Order Derivatives|Differentiability & Differentiation — Standard Formulas & Identities|Differentiability & Differentiation — Graphical & Geometrical Interpretation|Differentiability & Differentiation — JEE Main PYQ Pattern Drills|Differentiability & Differentiation — JEE Advanced Challenging & Multi-Concept|Differentiability & Differentiation — Domain Range & Boundary Cases'],
  ['m12_aod', 12, 'Maths', 'Applications of Derivatives (AOD)', 'Rate, Tangents & Monotonicity:Rate of Change|Tangents & Normals|Angle of Intersection|Increasing & Decreasing Intervals|Critical Points|Rate, Tangents & Monotonicity — Standard Formulas & Identities|Rate, Tangents & Monotonicity — Graphical & Geometrical Interpretation|Rate, Tangents & Monotonicity — JEE Main PYQ Pattern Drills|Rate, Tangents & Monotonicity — JEE Advanced Challenging & Multi-Concept|Rate, Tangents & Monotonicity — Domain Range & Boundary Cases;Extrema & Mean Value Theorems:First & Second Derivative Test|Global Maxima & Minima|Optimization Word Problems|Rolle’s & Lagrange MVT|Approximations & Inflection Points|Extrema & Mean Value Theorems — Standard Formulas & Identities|Extrema & Mean Value Theorems — Graphical & Geometrical Interpretation|Extrema & Mean Value Theorems — JEE Main PYQ Pattern Drills|Extrema & Mean Value Theorems — JEE Advanced Challenging & Multi-Concept|Extrema & Mean Value Theorems — Domain Range & Boundary Cases'],
  ['m12_indef', 12, 'Maths', 'Indefinite Integrals', 'Basic & Substitutions:Standard Integration Formulas|Integration by Substitution|Trigonometric Substitutions|Integrals dx/(ax²+bx+c)|Integrals (px+q)/(ax²+bx+c)|Basic & Substitutions — Standard Formulas & Identities|Basic & Substitutions — Graphical & Geometrical Interpretation|Basic & Substitutions — JEE Main PYQ Pattern Drills|Basic & Substitutions — JEE Advanced Challenging & Multi-Concept|Basic & Substitutions — Domain Range & Boundary Cases;Integration Methods:Integration by Parts (ILATE)|e^x[f(x)+f’(x)] Form|Partial Fractions|Irrational Algebraic Integrals|Special Integrals (x²±1)/(x⁴+kx²+1)|Integration Methods — Standard Formulas & Identities|Integration Methods — Graphical & Geometrical Interpretation|Integration Methods — JEE Main PYQ Pattern Drills|Integration Methods — JEE Advanced Challenging & Multi-Concept|Integration Methods — Domain Range & Boundary Cases'],
  ['m12_def_int', 12, 'Maths', 'Definite Integrals', 'Properties & Evaluation:Fundamental Theorem of Calculus|Substitution in Definite Integrals|King’s & Queen’s Properties|Even/Odd & Periodic Properties|Modulus & GIF Definite Integrals|Properties & Evaluation — Standard Formulas & Identities|Properties & Evaluation — Graphical & Geometrical Interpretation|Properties & Evaluation — JEE Main PYQ Pattern Drills|Properties & Evaluation — JEE Advanced Challenging & Multi-Concept|Properties & Evaluation — Domain Range & Boundary Cases;Advanced Rules & Inequalities:Leibniz Rule (Diff Under Integral)|Limit of a Sum|Walli’s Formula & Reduction|Estimation & Inequalities|Improper Integrals Basics|Advanced Rules & Inequalities — Standard Formulas & Identities|Advanced Rules & Inequalities — Graphical & Geometrical Interpretation|Advanced Rules & Inequalities — JEE Main PYQ Pattern Drills|Advanced Rules & Inequalities — JEE Advanced Challenging & Multi-Concept|Advanced Rules & Inequalities — Domain Range & Boundary Cases'],
  ['m12_area', 12, 'Maths', 'Area Under Curves (Applications of Integrals)', 'Standard Curve Areas:Area Bounded by Curve & X-axis|Area Bounded by Curve & Y-axis|Horizontal vs Vertical Strips|Area Involving Modulus & Inequalities|Symmetry & Shifting Origin|Standard Curve Areas — Standard Formulas & Identities|Standard Curve Areas — Graphical & Geometrical Interpretation|Standard Curve Areas — JEE Main PYQ Pattern Drills|Standard Curve Areas — JEE Advanced Challenging & Multi-Concept|Standard Curve Areas — Domain Range & Boundary Cases;Area Between Two Curves:Intersection Points & Sketching|Area Between Parabola & Line|Area Between Two Parabolas|Area of Circle & Ellipse Regions|Piecewise Curve Areas|Area Between Two Curves — Standard Formulas & Identities|Area Between Two Curves — Graphical & Geometrical Interpretation|Area Between Two Curves — JEE Main PYQ Pattern Drills|Area Between Two Curves — JEE Advanced Challenging & Multi-Concept|Area Between Two Curves — Domain Range & Boundary Cases'],
  ['m12_de', 12, 'Maths', 'Differential Equations', 'Formulation & Separable:Order & Degree of Diff Eqn|Eliminating Arbitrary Constants|Variable Separable Method|Reducible to Variable Separable|Polar Coordinates Diff Eqns|Formulation & Separable — Standard Formulas & Identities|Formulation & Separable — Graphical & Geometrical Interpretation|Formulation & Separable — JEE Main PYQ Pattern Drills|Formulation & Separable — JEE Advanced Challenging & Multi-Concept|Formulation & Separable — Domain Range & Boundary Cases;Standard Forms & Applications:Homogeneous Differential Equations|Reducible to Homogeneous|Linear First-Order (dy/dx + Py = Q)|Bernoulli’s & Exact Differentials|Orthogonal Trajectories & Growth/Decay|Standard Forms & Applications — Standard Formulas & Identities|Standard Forms & Applications — Graphical & Geometrical Interpretation|Standard Forms & Applications — JEE Main PYQ Pattern Drills|Standard Forms & Applications — JEE Advanced Challenging & Multi-Concept|Standard Forms & Applications — Domain Range & Boundary Cases'],
  ['m12_vectors', 12, 'Maths', 'Vector Algebra', 'Basics & Addition:Types of Vectors & Position Vector|Section Formula & Collinearity|Linear Combination & Coplanarity|Direction Cosines & Ratios|Angle Bisector Vectors|Basics & Addition — Standard Formulas & Identities|Basics & Addition — Graphical & Geometrical Interpretation|Basics & Addition — JEE Main PYQ Pattern Drills|Basics & Addition — JEE Advanced Challenging & Multi-Concept|Basics & Addition — Domain Range & Boundary Cases;Products of Vectors:Scalar (Dot) Product & Projection|Vector (Cross) Product & Area|Scalar Triple Product [a b c]|Vector Triple Product a×(b×c)|Reciprocal System & Vector Equations|Products of Vectors — Standard Formulas & Identities|Products of Vectors — Graphical & Geometrical Interpretation|Products of Vectors — JEE Main PYQ Pattern Drills|Products of Vectors — JEE Advanced Challenging & Multi-Concept|Products of Vectors — Domain Range & Boundary Cases'],
  ['m12_3d', 12, 'Maths', 'Three-Dimensional (3D) Geometry', 'Lines in 3D:Distance & Section Formula in 3D|Direction Cosines & Ratios|Vector & Cartesian Equations of Line|Angle Intersection & Skew Lines|Shortest Distance & Foot of Perpendicular|Lines in 3D — Standard Formulas & Identities|Lines in 3D — Graphical & Geometrical Interpretation|Lines in 3D — JEE Main PYQ Pattern Drills|Lines in 3D — JEE Advanced Challenging & Multi-Concept|Lines in 3D — Domain Range & Boundary Cases;Planes in 3D:Equations of Plane|Angle Between Planes & Line-Plane|Distance of Point from Plane|Coplanarity & Family of Planes|Image of Point in Plane|Planes in 3D — Standard Formulas & Identities|Planes in 3D — Graphical & Geometrical Interpretation|Planes in 3D — JEE Main PYQ Pattern Drills|Planes in 3D — JEE Advanced Challenging & Multi-Concept|Planes in 3D — Domain Range & Boundary Cases'],
  ['m12_prob12', 12, 'Maths', 'Probability (Class 12)', 'Conditional & Bayes’ Theorem:Conditional Probability|Multiplication Theorem|Independent Events|Law of Total Probability|Bayes’ Theorem|Conditional & Bayes’ Theorem — Standard Formulas & Identities|Conditional & Bayes’ Theorem — Graphical & Geometrical Interpretation|Conditional & Bayes’ Theorem — JEE Main PYQ Pattern Drills|Conditional & Bayes’ Theorem — JEE Advanced Challenging & Multi-Concept|Conditional & Bayes’ Theorem — Domain Range & Boundary Cases;Random Variables & Distributions:Probability Distribution|Mean & Variance of Random Variable|Bernoulli Trials|Binomial Distribution|Geometrical & Poisson Basics|Random Variables & Distributions — Standard Formulas & Identities|Random Variables & Distributions — Graphical & Geometrical Interpretation|Random Variables & Distributions — JEE Main PYQ Pattern Drills|Random Variables & Distributions — JEE Advanced Challenging & Multi-Concept|Random Variables & Distributions — Domain Range & Boundary Cases'],
  ['m12_lpp', 12, 'Maths', 'Linear Programming (LPP)', 'Formulation & Constraints:Objective Function (Max/Min)|Decision Variables|Linear Inequality Constraints|Non-Negativity Restrictions|Diet & Manufacturing Problems|Formulation & Constraints — Standard Formulas & Identities|Formulation & Constraints — Graphical & Geometrical Interpretation|Formulation & Constraints — JEE Main PYQ Pattern Drills|Formulation & Constraints — JEE Advanced Challenging & Multi-Concept|Formulation & Constraints — Domain Range & Boundary Cases;Graphical Solution:Half-Plane Plotting|Feasible & Infeasible Regions|Corner Point Method|Bounded vs Unbounded Feasible Region|Multiple Optimal Solutions|Graphical Solution — Standard Formulas & Identities|Graphical Solution — Graphical & Geometrical Interpretation|Graphical Solution — JEE Main PYQ Pattern Drills|Graphical Solution — JEE Advanced Challenging & Multi-Concept|Graphical Solution — Domain Range & Boundary Cases']
];

function expandTopics(chapterId, raw) {
  return String(raw || '').split(';').filter(Boolean).map((entry, ti) => {
    const [titlePart, subsPart] = entry.split(':');
    const topicId = `${chapterId}_t${ti + 1}`;
    const subtopics = String(subsPart || '').split('|').filter(Boolean).map((sub, si) => ({
      id: `${topicId}_s${si + 1}`,
      title: sub.trim()
    }));
    return { id: topicId, title: (titlePart || 'Topic').trim(), subtopics };
  });
}

export const JEE_SYLLABUS_CATALOG = RAW_CATALOG.map(([id, classLevel, subject, title, raw]) => ({
  id,
  classLevel,
  subject,
  title,
  topics: expandTopics(id, raw)
}));

export function defaultSyllabusState() {
  return {
    version: 1,
    statuses: {}, // chapterId -> 'not_started' | 'running' | 'completed' | 'backlog'
    checked: {},  // topicId or subtopicId -> true
    lectureLogs: [], // [{ id, at, chapterId, subject, chapterTitle, coveredIds, note }]
    customChapters: [], // [{ id, classLevel, subject, title, topics: [] }]
    customTopics: {} // chapterId -> [{ id, title, subtopics: [{ id, title }] }]
  };
}

export function loadSyllabusState(storage = typeof localStorage !== 'undefined' ? localStorage : null) {
  try {
    const parsed = JSON.parse(storage?.getItem(SYLLABUS_STORAGE_KEY) || '{}');
    return {
      ...defaultSyllabusState(),
      ...parsed,
      statuses: parsed.statuses && typeof parsed.statuses === 'object' ? parsed.statuses : {},
      checked: parsed.checked && typeof parsed.checked === 'object' ? parsed.checked : {},
      lectureLogs: Array.isArray(parsed.lectureLogs) ? parsed.lectureLogs : [],
      customChapters: Array.isArray(parsed.customChapters) ? parsed.customChapters : [],
      customTopics: parsed.customTopics && typeof parsed.customTopics === 'object' ? parsed.customTopics : {}
    };
  } catch {
    return defaultSyllabusState();
  }
}

export function saveSyllabusState(state, storage = typeof localStorage !== 'undefined' ? localStorage : null) {
  try {
    storage?.setItem(SYLLABUS_STORAGE_KEY, JSON.stringify(state));
  } catch {}
  return state;
}

export function getMergedChapters(state) {
  const customMap = state?.customTopics || {};
  const base = JEE_SYLLABUS_CATALOG.map(ch => ({
    ...ch,
    topics: [...ch.topics, ...(customMap[ch.id] || [])]
  }));
  const customChapters = (state?.customChapters || []).map(ch => ({
    ...ch,
    topics: [...(ch.topics || []), ...(customMap[ch.id] || [])]
  }));
  return [...base, ...customChapters];
}

export function leafIdsForChapter(chapter) {
  const ids = [];
  for (const t of chapter.topics || []) {
    if (t.subtopics && t.subtopics.length) {
      for (const s of t.subtopics) ids.push(s.id);
    } else {
      ids.push(t.id);
    }
  }
  return ids;
}

export function chapterProgress(chapter, state) {
  const leafIds = leafIdsForChapter(chapter);
  const doneCount = leafIds.filter(id => state.checked?.[id]).length;
  const total = leafIds.length;
  const status = state.statuses?.[chapter.id] || (total > 0 && doneCount === total ? 'completed' : doneCount > 0 ? 'running' : 'not_started');
  const percent = status === 'completed' ? 100 : total ? Math.round((doneCount / total) * 100) : 0;
  return { doneCount, total, percent, status };
}

export function computeSyllabusStats(state) {
  const chapters = getMergedChapters(state);
  const summary = {
    totalChapters: chapters.length,
    completedChapters: 0,
    runningChapters: 0,
    backlogChapters: 0,
    byClass: { 11: { total: 0, completed: 0, percent: 0 }, 12: { total: 0, completed: 0, percent: 0 } },
    bySubject: { Physics: { total: 0, completed: 0, percent: 0 }, Chemistry: { total: 0, completed: 0, percent: 0 }, Maths: { total: 0, completed: 0, percent: 0 } }
  };
  let sum11 = 0, sum12 = 0;
  const subSums = { Physics: 0, Chemistry: 0, Maths: 0 };

  for (const ch of chapters) {
    const p = chapterProgress(ch, state);
    if (p.status === 'completed') summary.completedChapters++;
    if (p.status === 'running') summary.runningChapters++;
    if (p.status === 'backlog') summary.backlogChapters++;

    const cBucket = summary.byClass[ch.classLevel] || summary.byClass[11];
    cBucket.total++;
    if (p.status === 'completed') cBucket.completed++;
    if (ch.classLevel === 11) sum11 += p.percent;
    else sum12 += p.percent;

    const sBucket = summary.bySubject[ch.subject];
    if (sBucket) {
      sBucket.total++;
      if (p.status === 'completed') sBucket.completed++;
      subSums[ch.subject] += p.percent;
    }
  }

  summary.byClass[11].percent = summary.byClass[11].total ? Math.round(sum11 / summary.byClass[11].total) : 0;
  summary.byClass[12].percent = summary.byClass[12].total ? Math.round(sum12 / summary.byClass[12].total) : 0;
  for (const k of Object.keys(summary.bySubject)) {
    const b = summary.bySubject[k];
    b.percent = b.total ? Math.round(subSums[k] / b.total) : 0;
  }
  return summary;
}

export function toggleSyllabusLeaf(state, leafId, chapter) {
  const checked = { ...(state.checked || {}) };
  checked[leafId] = !checked[leafId];
  const next = { ...state, checked, statuses: { ...(state.statuses || {}) } };
  if (chapter) {
    const allIds = leafIdsForChapter(chapter);
    const done = allIds.filter(id => checked[id]).length;
    if (allIds.length > 0 && done === allIds.length) next.statuses[chapter.id] = 'completed';
    else if (done > 0 && next.statuses[chapter.id] !== 'backlog') next.statuses[chapter.id] = 'running';
  }
  return next;
}

export function setChapterStatus(state, chapterId, status, chapter = null) {
  const next = { ...state, statuses: { ...(state.statuses || {}), [chapterId]: status }, checked: { ...(state.checked || {}) } };
  if (status === 'completed' && chapter) {
    for (const id of leafIdsForChapter(chapter)) next.checked[id] = true;
  }
  return next;
}

export function addCustomSyllabusItem(state, { kind, classLevel = 11, subject = 'Physics', chapterId, topicId, title }) {
  const clean = String(title || '').trim().slice(0, 120);
  if (!clean) throw new Error('Enter a name.');
  const next = {
    ...state,
    customChapters: [...(state.customChapters || [])],
    customTopics: { ...(state.customTopics || {}) }
  };

  if (kind === 'chapter') {
    const id = 'ch_custom_' + uid().slice(0, 8);
    next.customChapters.push({ id, classLevel: Number(classLevel) === 12 ? 12 : 11, subject, title: clean, topics: [] });
    return { state: next, id };
  }

  if (kind === 'topic') {
    const id = 'top_custom_' + uid().slice(0, 8);
    const existing = [...(next.customTopics[chapterId] || [])];
    existing.push({ id, title: clean, subtopics: [] });
    next.customTopics[chapterId] = existing;
    return { state: next, id };
  }

  if (kind === 'subtopic') {
    const id = 'sub_custom_' + uid().slice(0, 8);
    const baseChapter = getMergedChapters(state).find(c => c.id === chapterId);
    const baseTopic = baseChapter?.topics.find(t => t.id === topicId);
    if (!baseTopic) throw new Error('Topic not found.');
    // Clone topic into customTopics override or append directly if already custom
    const list = [...(next.customTopics[chapterId] || [])];
    const customIdx = list.findIndex(t => t.id === topicId);
    if (customIdx >= 0) {
      list[customIdx] = { ...list[customIdx], subtopics: [...(list[customIdx].subtopics || []), { id, title: clean }] };
      next.customTopics[chapterId] = list;
    } else {
      // Base topic: mutate copy cleanly inside customTopics? Better: add a clean custom subtopic bucket if needed or attach on base?
      // Since base catalog is shared constant, store extra subtopics under customTopics with matching topicId or standalone topic!
      list.push({ id: id + '_wrap', title: `${baseTopic.title} · ${clean}`, subtopics: [{ id, title: clean }] });
      next.customTopics[chapterId] = list;
    }
    return { state: next, id };
  }
  throw new Error('Unknown syllabus item type.');
}

export function logLectureCoverage(state, { chapterId, coveredIds = [], note = '' }) {
  const ch = getMergedChapters(state).find(c => c.id === chapterId);
  if (!ch) throw new Error('Choose a valid chapter.');
  const checked = { ...(state.checked || {}) };
  for (const id of coveredIds) checked[id] = true;
  const statuses = { ...(state.statuses || {}) };
  const leaves = leafIdsForChapter(ch);
  const doneCount = leaves.filter(id => checked[id]).length;
  statuses[ch.id] = leaves.length > 0 && doneCount === leaves.length ? 'completed' : statuses[ch.id] === 'backlog' ? 'backlog' : 'running';

  const entry = {
    id: 'lec_' + uid().slice(0, 8),
    at: Date.now(),
    chapterId: ch.id,
    subject: ch.subject,
    chapterTitle: ch.title,
    coveredCount: coveredIds.length,
    note: String(note || '').trim().slice(0, 200)
  };
  const lectureLogs = [entry, ...(state.lectureLogs || [])].slice(0, 100);
  return { ...state, checked, statuses, lectureLogs };
}

/** Synchronize chapter backlog status directly with today's/planner To-Do tasks. */
export function buildBacklogTaskSync(chapter, isBacklog) {
  const id = `task_backlog_${chapter.id}`;
  if (isBacklog) {
    return {
      id,
      type: 'task',
      title: `[Backlog · Cl ${chapter.classLevel} ${chapter.subject}] ${chapter.title}`.slice(0, 200),
      done: false,
      priority: 3,
      date: dayKey(),
      backlogChapterId: chapter.id
    };
  }
  return { id, type: 'task', deleted: true, title: chapter.title, done: true, date: dayKey() };
}

function parseHHMM(hhmm, fallback = 18 * 60) {
  const m = String(hhmm || '').match(/^(\d{1,2}):(\d{2})$/);
  if (!m) return fallback;
  return Math.max(0, Math.min(23 * 60 + 59, Number(m[1]) * 60 + Number(m[2])));
}

function formatMin(m) {
  const norm = ((m % 1440) + 1440) % 1440;
  return `${String(Math.floor(norm / 60)).padStart(2, '0')}:${String(norm % 60).padStart(2, '0')}`;
}

function busyIntervalsForDate(schedules = [], isoDate, dow) {
  const intervals = [];
  for (const sc of schedules) {
    if (!sc || sc.deleted || !sc.enabled) continue;
    if (Array.isArray(sc.skipDates) && sc.skipDates.includes(isoDate)) continue;
    const matchesDate = sc.date ? sc.date === isoDate : Array.isArray(sc.days) ? sc.days.includes(dow) : true;
    if (!matchesDate) continue;
    if (Array.isArray(sc.blocks) && sc.blocks.length) {
      for (const b of sc.blocks) {
        if (!b || b.isBreak) continue;
        const s = parseHHMM(b.start, -1);
        const e = parseHHMM(b.end, -1);
        if (s >= 0 && e > s) intervals.push([s, e]);
      }
    } else if (sc.time) {
      const s = parseHHMM(sc.time, -1);
      const mins = Math.max(15, Number(sc.minutes) || 60);
      if (s >= 0) intervals.push([s, Math.min(24 * 60, s + mins)]);
    }
  }
  return intervals.sort((a, b) => a[0] - b[0]);
}

function nextClashFreeStart(candidateMin, durationMin, busyIntervals) {
  let start = candidateMin;
  for (let guard = 0; guard < 12; guard++) {
    const end = start + durationMin;
    const clash = busyIntervals.find(([bs, be]) => start < be && end > bs);
    if (!clash) break;
    start = clash[1] + 15;
  }
  if (start + durationMin > 23 * 60 + 30) start = Math.max(6 * 60, Math.min(22 * 60, candidateMin));
  return start;
}

function nextFocusTarget(ch, state, preferredTopicId = '') {
  const checked = state?.checked || {};
  if (preferredTopicId) {
    const t = ch.topics.find(x => x.id === preferredTopicId);
    if (t) {
      const uncheckedSub = t.subtopics.find(s => !checked[s.id]);
      return uncheckedSub ? `${t.title} → ${uncheckedSub.title}` : t.title;
    }
  }
  for (const t of ch.topics) {
    if (!t.subtopics.length && !checked[t.id]) return t.title;
    const sub = t.subtopics.find(s => !checked[s.id]);
    if (sub) return `${t.title} → ${sub.title}`;
  }
  return ch.topics[0]?.title || 'Full Chapter PYQs';
}

/** Generate a 7-day JEE study plan + To-Do tasks honoring class/subject/chapter/topic, FR05/tuition load, and spaced revision. */
export function buildLocalWeeklyStudyPlan(state, {
  classFilter = 'all',
  subjectFilter = 'all',
  chapterId = '',
  topicId = '',
  focusMode = 'balanced',
  dailyHours = 4,
  startHour = '18:00',
  blockMinutes = 60,
  schedules = [],
  includeRevision = true,
  revisedMap = {},
  preferenceText = ''
} = {}) {
  let chapters = getMergedChapters(state);
  if (classFilter && classFilter !== 'all') chapters = chapters.filter(c => String(c.classLevel) === String(classFilter));
  if (subjectFilter && subjectFilter !== 'all') chapters = chapters.filter(c => c.subject === subjectFilter);
  if (chapterId) {
    const picked = chapters.find(c => c.id === chapterId);
    if (picked) chapters = [picked, ...chapters.filter(c => c.id !== chapterId)];
  }
  if (!chapters.length) chapters = getMergedChapters(state);

  const backlogs = chapters.filter(c => chapterProgress(c, state).status === 'backlog');
  const running = chapters.filter(c => chapterProgress(c, state).status === 'running');
  const fresh = chapters.filter(c => chapterProgress(c, state).status === 'not_started');
  const completed = chapters.filter(c => chapterProgress(c, state).status === 'completed');

  let queue = [];
  if (chapterId) {
    queue = [chapters[0]];
  } else if (focusMode === 'backlog') {
    queue = [...backlogs, ...running, ...fresh];
  } else if (focusMode === 'running') {
    queue = [...running, ...backlogs, ...fresh];
  } else if (focusMode === 'revision') {
    queue = [...completed, ...running, ...backlogs, ...fresh];
  } else {
    const pool = [...backlogs, ...running, ...fresh];
    const p = pool.filter(c => c.subject === 'Physics');
    const ch = pool.filter(c => c.subject === 'Chemistry');
    const m = pool.filter(c => c.subject === 'Maths');
    const maxLen = Math.max(p.length, ch.length, m.length);
    for (let i = 0; i < maxLen; i++) {
      if (p[i]) queue.push(p[i]);
      if (ch[i]) queue.push(ch[i]);
      if (m[i]) queue.push(m[i]);
    }
  }
  if (!queue.length) queue = chapters.slice(0, 14);

  const now = Date.now();
  const revPool = chapterId ? [] : chapters.filter(c => {
    const st = chapterProgress(c, state).status;
    if (st !== 'completed' && st !== 'running') return false;
    const last = Number(revisedMap?.[c.id] || 0);
    return !last || (now - last) >= 3 * 86400000;
  });

  const baseSlots = Math.max(1, Math.min(6, Math.round((Number(dailyHours) * 60) / blockMinutes)));
  const startMin = parseHHMM(startHour, 18 * 60);
  const tasks = [];
  const blocks = [];
  let cursor = 0;
  let revCursor = 0;
  const singleChapterStages = chapterId
    ? (() => {
        const ch = queue[0];
        const items = [];
        const pickedTopics = topicId ? ch.topics.filter(t => t.id === topicId) : ch.topics;
        for (const t of pickedTopics) {
          const subs = t.subtopics.filter(s => !state?.checked?.[s.id]);
          if (subs.length) {
            for (const s of subs) items.push(`${t.title} → ${s.title}`);
          } else {
            items.push(t.title);
          }
        }
        items.push('NCERT & Solved Examples', 'DPP & JEE Main PYQs', 'JEE Advanced Numericals & Mistake Review');
        return items;
      })()
    : null;

  for (let d = 0; d < 7; d++) {
    const dt = new Date();
    dt.setDate(dt.getDate() + d);
    const isoDate = dayKey(dt.getTime());
    const dow = dt.getDay();
    const busy = busyIntervalsForDate(schedules, isoDate, dow);
    const classMins = busy.reduce((sum, [s, e]) => sum + (e - s), 0);

    // Lighter self-study load on heavy class/tuition days, deeper load on free days
    let daySlots = baseSlots;
    let dayStart = startMin;
    if (classMins >= 180) {
      daySlots = Math.max(1, Math.floor(baseSlots * 0.5));
      dayStart = Math.max(startMin, (busy[busy.length - 1]?.[1] || startMin) + 20);
    } else if (classMins >= 60) {
      daySlots = Math.max(1, Math.ceil(baseSlots * 0.7));
    } else if (classMins === 0 && baseSlots < 5) {
      daySlots = baseSlots + 1; // extra block on off-class day
    }

    let minCursor = dayStart;
    const dayTag = classMins >= 180 ? 'Class day · Light load' : classMins >= 60 ? 'Moderate class day' : 'Free day · Deep study';

    for (let slot = 0; slot < daySlots; slot++) {
      const ch = queue[cursor % queue.length];
      const targetTopic = singleChapterStages
        ? singleChapterStages[cursor % singleChapterStages.length]
        : nextFocusTarget(ch, state, ch.id === chapterId ? topicId : '');
      cursor++;
      const status = chapterProgress(ch, state).status;
      const prefix = focusMode === 'revision' ? 'Revise & PYQ' : status === 'backlog' ? 'Clear Backlog' : status === 'running' ? 'Practice' : 'Study';
      const title = `${prefix}: Cl ${ch.classLevel} ${ch.subject} · ${ch.title} (${targetTopic})`.slice(0, 150);
      const slotStart = nextClashFreeStart(minCursor, blockMinutes, busy);
      minCursor = slotStart + blockMinutes + 15;
      tasks.push({ id: `task_ai_${isoDate}_${slot}_${uid().slice(0, 4)}`, type: 'task', title, done: false, priority: status === 'backlog' ? 3 : 2, date: isoDate });
      blocks.push({ date: isoDate, dayOfWeek: dow, time: formatMin(slotStart), minutes: blockMinutes, title: `${title} · ${dayTag}`, subject: ch.subject });
    }

    // Add 1 focused 30-min spaced revision suggestion if enabled and chapters are due
    if (includeRevision && (revPool.length || (chapterId && d % 2 === 1))) {
      const rch = revPool.length ? revPool[revCursor % revPool.length] : queue[0];
      revCursor++;
      const rTopic = revPool.length ? nextFocusTarget(rch, state) : 'Active Recall & Formula Sheet';
      const revTitle = `[Revision] Active Recall & PYQs: Cl ${rch.classLevel} ${rch.subject} · ${rch.title} (${rTopic})`.slice(0, 150);
      const revStart = nextClashFreeStart(minCursor, 30, busy);
      tasks.push({ id: `task_rev_${isoDate}_${uid().slice(0, 4)}`, type: 'task', title: revTitle, done: false, priority: 2, date: isoDate });
      blocks.push({ date: isoDate, dayOfWeek: dow, time: formatMin(revStart), minutes: 30, title: revTitle, subject: rch.subject });
    }
  }

  const scopeLabel = chapterId ? chapters[0]?.title : `${classFilter === 'all' ? 'Cl 11+12' : 'Cl ' + classFilter} ${subjectFilter === 'all' ? 'PCM' : subjectFilter}`;
  return {
    provider: 'local',
    summary: `${blocks.length} clash-free blocks (${scopeLabel}, lighter on class days${includeRevision ? ' + spaced revisions' : ''}${preferenceText ? ` · "${preferenceText.slice(0, 40)}"` : ''}).`,
    tasks,
    blocks
  };
}

export async function generateAIWeeklyStudyPlan(state, {
  classFilter = 'all',
  subjectFilter = 'all',
  chapterId = '',
  topicId = '',
  preferenceText = '',
  focusMode = 'balanced',
  dailyHours = 4,
  startHour = '18:00',
  schedules = [],
  includeRevision = true,
  revisedMap = {},
  localKey = '',
  model = DEFAULT_AI_MODEL
} = {}) {
  const localFallback = buildLocalWeeklyStudyPlan(state, {
    classFilter, subjectFilter, chapterId, topicId, focusMode, dailyHours, startHour, schedules, includeRevision, revisedMap, preferenceText
  });
  const chapters = getMergedChapters(state).filter(c =>
    (classFilter === 'all' || String(c.classLevel) === String(classFilter)) &&
    (subjectFilter === 'all' || c.subject === subjectFilter)
  );
  const prioritized = (chapterId ? [chapters.find(c => c.id === chapterId)].filter(Boolean) : chapters)
    .map(c => ({
      id: c.id,
      title: `Cl${c.classLevel} ${c.subject}: ${c.title} (${nextFocusTarget(c, state, c.id === chapterId ? topicId : '')}) [${chapterProgress(c, state).status}]`,
      priority: c.id === chapterId || chapterProgress(c, state).status === 'backlog' ? 3 : 2
    }))
    .slice(0, 35);

  if (localKey) {
    try {
      const res = await generateDirectAI({
        kind: 'plan',
        input: {
          date: dayKey(),
          period: 'week',
          start: startHour,
          end: '23:00',
          minutes: 60,
          preference: `${chapterId ? 'STRICTLY plan ONLY the selected single chapter, do NOT add any other chapter/class/subject. ' : ''}${preferenceText || focusMode}; lighter load on class days; include spaced revision=${includeRevision}`,
          tasks: prioritized
        },
        key: localKey,
        model: model || DEFAULT_AI_MODEL
      });
      if (Array.isArray(res?.blocks) && res.blocks.length) {
        const tasks = res.blocks.map((b, idx) => ({
          id: `task_ai_${b.date}_${idx}_${uid().slice(0, 4)}`,
          type: 'task',
          title: b.title.slice(0, 150),
          done: false,
          priority: 2,
          date: b.date
        }));
        const blocks = res.blocks.map(b => ({
          date: b.date,
          dayOfWeek: new Date(b.date + 'T12:00:00').getDay(),
          time: b.time,
          minutes: b.minutes,
          title: b.title,
          subject: b.title.split(':')[0] || 'Study'
        }));
        return { provider: 'ai', summary: res.summary || `AI planned ${blocks.length} sessions.`, tasks, blocks };
      }
    } catch {}
  }
  return localFallback;
}
