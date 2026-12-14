import { Suspense, useMemo, useRef } from "react";
import { Canvas, useFrame, useLoader, useThree } from "@react-three/fiber";
import { ContactShadows, Html, OrbitControls, Sparkles } from "@react-three/drei";
import * as THREE from "three";
import { GLTFLoader } from "three/examples/jsm/loaders/GLTFLoader.js";

export type FabricLook = "silk" | "satin" | "wool" | "cotton";
export type GarmentPart = "bodice" | "skirt" | "trim" | null;

const FABRIC_VISUALS: Record<FabricLook, { roughness: number; sheen: number; clearcoat: number }> = {
  silk: { roughness: 0.28, sheen: 0.9, clearcoat: 0.1 },
  satin: { roughness: 0.16, sheen: 1, clearcoat: 0.25 },
  wool: { roughness: 0.86, sheen: 0.15, clearcoat: 0 },
  cotton: { roughness: 0.94, sheen: 0.05, clearcoat: 0 }
};

function useSkirtGeometry() {
  return useMemo(() => {
    const segments = 96;
    const rings = 34;
    const drop = 2.15;
    const positions: number[] = [];
    const indices: number[] = [];
    for (let i = 0; i <= rings; i++) {
      const t = i / rings;
      const y = -drop * t;
      const radius = 0.4 + (1.18 - 0.4) * Math.pow(t, 1.25);
      for (let j = 0; j <= segments; j++) {
        const angle = (j / segments) * Math.PI * 2;
        const wave = Math.sin(angle * 7 + t * 4) * 0.055 * t;
        const flare = Math.cos(angle * 3) * 0.03 * t;
        const r = radius + wave + flare;
        positions.push(Math.cos(angle) * r, y, Math.sin(angle) * r);
      }
    }
    for (let i = 0; i < rings; i++) {
      for (let j = 0; j < segments; j++) {
        const a = i * (segments + 1) + j;
        const b = a + segments + 1;
        indices.push(a, b, a + 1, b, b + 1, a + 1);
      }
    }
    const geometry = new THREE.BufferGeometry();
    geometry.setAttribute("position", new THREE.Float32BufferAttribute(positions, 3));
    geometry.setIndex(indices);
    geometry.computeVertexNormals();
    return geometry;
  }, []);
}

function DressForm({
  color = "#E8E2D4",
  accent = "#C9A227",
  fabric = "silk",
  spin = false,
  highlight = null,
  onPart
}: {
  color?: string;
  accent?: string;
  fabric?: FabricLook;
  spin?: boolean;
  highlight?: GarmentPart;
  onPart?: (part: GarmentPart) => void;
}) {
  const skirtGeometry = useSkirtGeometry();
  const group = useRef<THREE.Group>(null);
  const visual = FABRIC_VISUALS[fabric];

  useFrame((_, delta) => {
    if (spin && group.current) group.current.rotation.y += delta * 0.28;
  });

  const bodiceColor = highlight === "bodice" ? accent : color;
  const skirtColor = highlight === "skirt" ? accent : color;

  return (
    <group ref={group} position={[0, 2.2, 0]}>
      <mesh geometry={skirtGeometry} castShadow receiveShadow>
        <meshPhysicalMaterial
          color={skirtColor}
          roughness={visual.roughness}
          metalness={0.04}
          sheen={visual.sheen}
          sheenRoughness={0.35}
          sheenColor={accent}
          clearcoat={visual.clearcoat}
          clearcoatRoughness={0.4}
          side={THREE.DoubleSide}
        />
      </mesh>
      <mesh position={[0, 0.47, 0]} castShadow>
        <cylinderGeometry args={[0.34, 0.43, 0.95, 64, 1, true]} />
        <meshPhysicalMaterial
          color={bodiceColor}
          roughness={visual.roughness}
          metalness={0.04}
          sheen={visual.sheen}
          sheenRoughness={0.35}
          sheenColor={accent}
          clearcoat={visual.clearcoat}
          side={THREE.DoubleSide}
        />
      </mesh>
      <mesh position={[0, 0.955, 0]} rotation={[Math.PI / 2, 0, 0]}>
        <torusGeometry args={[0.29, 0.014, 12, 64]} />
        <meshStandardMaterial color={accent} metalness={0.9} roughness={0.25} emissive={accent} emissiveIntensity={0.08} />
      </mesh>
      <mesh position={[0, 0.02, 0]} rotation={[Math.PI / 2, 0, 0]}>
        <torusGeometry args={[0.435, 0.018, 12, 80]} />
        <meshStandardMaterial color={accent} metalness={0.92} roughness={0.22} emissive={accent} emissiveIntensity={0.12} />
      </mesh>
      <mesh position={[0, 1.06, 0]}>
        <cylinderGeometry args={[0.11, 0.14, 0.2, 32]} />
        <meshStandardMaterial color="#202024" metalness={0.6} roughness={0.4} />
      </mesh>
      <mesh position={[0, 1.2, 0]}>
        <sphereGeometry args={[0.105, 24, 24]} />
        <meshStandardMaterial color={accent} metalness={0.9} roughness={0.18} />
      </mesh>
      {onPart ? (
        <>
          <Html position={[0.72, 0.5, 0]} center distanceFactor={7}>
            <button className="three-hotspot" onClick={() => onPart(highlight === "bodice" ? null : "bodice")}>
              Bodice
            </button>
          </Html>
          <Html position={[1.02, -1.1, 0]} center distanceFactor={7}>
            <button className="three-hotspot" onClick={() => onPart(highlight === "skirt" ? null : "skirt")}>
              Skirt
            </button>
          </Html>
          <Html position={[-0.55, 0.05, 0.2]} center distanceFactor={7}>
            <button className="three-hotspot" onClick={() => onPart(highlight === "trim" ? null : "trim")}>
              Trim
            </button>
          </Html>
        </>
      ) : null}
    </group>
  );
}

export function Pedestal({ accent = "#C9A227", radius = 1.45 }: { accent?: string; radius?: number }) {
  return (
    <group>
      <mesh position={[0, -0.14, 0]} receiveShadow castShadow>
        <cylinderGeometry args={[radius, radius * 1.06, 0.26, 64]} />
        <meshStandardMaterial color="#101013" metalness={0.65} roughness={0.32} />
      </mesh>
      <mesh position={[0, 0, 0]} rotation={[Math.PI / 2, 0, 0]}>
        <torusGeometry args={[radius, 0.012, 10, 96]} />
        <meshStandardMaterial color={accent} metalness={1} roughness={0.2} emissive={accent} emissiveIntensity={0.3} />
      </mesh>
    </group>
  );
}

function SceneLights({ accent = "#C9A227" }: { accent?: string }) {
  return (
    <>
      <ambientLight intensity={0.5} />
      <hemisphereLight args={["#cfc6b2", "#08080a", 0.35]} />
      <spotLight position={[4.5, 7, 4]} angle={0.5} penumbra={0.8} intensity={140} color="#f4ead0" castShadow />
      <spotLight position={[-5, 6, -3]} angle={0.6} penumbra={1} intensity={80} color={accent} />
      <pointLight position={[0, 3.5, 3]} intensity={18} color="#ffffff" distance={12} />
      <directionalLight position={[0, 8, 2]} intensity={0.9} color="#dfe6ea" />
    </>
  );
}

function GlbModel({ url }: { url: string }) {
  const gltf = useLoader(GLTFLoader, url);
  return <primitive object={gltf.scene} />;
}

export function GarmentCanvas({
  color,
  accent,
  fabric,
  spin,
  highlight,
  onPart,
  glbUrl
}: {
  color: string;
  accent: string;
  fabric: FabricLook;
  spin: boolean;
  highlight?: GarmentPart;
  onPart?: (part: GarmentPart) => void;
  glbUrl?: string | null;
}) {
  return (
    <Canvas shadows camera={{ position: [4.2, 3.1, 6.4], fov: 38 }} gl={{ antialias: true }}>
      <color attach="background" args={["#09090b"]} />
      <fog attach="fog" args={["#09090b", 10, 26]} />
      <SceneLights accent={accent} />
      {glbUrl ? (
        <Suspense fallback={null}>
          <group position={[0, 0.1, 0]}>
            <GlbModel url={glbUrl} />
          </group>
        </Suspense>
      ) : (
        <>
          <DressForm color={color} accent={accent} fabric={fabric} spin={spin} highlight={highlight} onPart={onPart} />
          <Pedestal accent={accent} />
          <Sparkles count={40} scale={[3.4, 4.4, 3.4]} size={1.6} speed={0.25} color={accent} position={[0, 2.1, 0]} opacity={0.5} />
        </>
      )}
      <ContactShadows position={[0, -0.01, 0]} opacity={0.75} scale={14} blur={2.6} far={5} color="#000000" />
      <OrbitControls
        enablePan={false}
        minDistance={4}
        maxDistance={11}
        minPolarAngle={0.5}
        maxPolarAngle={1.48}
        target={[0, 1.9, 0]}
      />
    </Canvas>
  );
}

function RunwayCamera({ active }: { active: number | null }) {
  const { camera } = useThree();
  useFrame((state) => {
    const t = state.clock.elapsedTime;
    const targetX = active === null ? Math.sin(t * 0.13) * 2.6 : [-3.1, 0, 3.1][active] * 0.4;
    camera.position.x += (targetX - camera.position.x) * 0.02;
    camera.position.y += (2.4 + Math.sin(t * 0.22) * 0.14 - camera.position.y) * 0.04;
    camera.position.z += (8.2 - Math.cos(t * 0.1) * 0.35 - camera.position.z) * 0.02;
    camera.lookAt(0, 1.55, 0);
  });
  return null;
}

export function ShowroomCanvas({
  looks,
  active
}: {
  looks: { name: string; color: string; accent: string; fabric: FabricLook }[];
  active: number | null;
}) {
  const positions = [-3.1, 0, 3.1];
  return (
    <Canvas shadows camera={{ position: [0, 2.4, 8.2], fov: 42 }} gl={{ antialias: true }}>
      <color attach="background" args={["#070709"]} />
      <fog attach="fog" args={["#070709", 9, 24]} />
      <SceneLights />
      <RunwayCamera active={active} />
      <mesh rotation={[-Math.PI / 2, 0, 0]} position={[0, 0, 0]} receiveShadow>
        <planeGeometry args={[34, 8.5]} />
        <meshStandardMaterial color="#0a0a0d" metalness={0.72} roughness={0.24} />
      </mesh>
      {[-4.15, 4.15].map((z) => (
        <mesh key={z} position={[0, 0.012, z]}>
          <boxGeometry args={[34, 0.012, 0.035]} />
          <meshStandardMaterial color="#C9A227" metalness={1} roughness={0.18} emissive="#C9A227" emissiveIntensity={0.55} />
        </mesh>
      ))}
      {looks.slice(0, 3).map((look, index) => {
        const x = positions[index] ?? 0;
        const isActive = active === index;
        return (
          <group key={look.name + index} position={[x, 0, index === 1 ? 0.4 : -0.3]} scale={isActive ? 0.94 : 0.82}>
            <Pedestal accent={look.accent} radius={1.25} />
            <group position={[0, 0.02, 0]} rotation={[0, index * 0.6, 0]}>
              <DressForm color={look.color} accent={look.accent} fabric={look.fabric} spin />
            </group>
          </group>
        );
      })}
      <Sparkles count={150} scale={[15, 4, 7]} size={1.8} speed={0.18} opacity={0.4} color="#C9A227" position={[0, 2.4, 0]} />
      <ContactShadows position={[0, 0.015, 0]} opacity={0.6} scale={26} blur={3} far={6} color="#000000" />
    </Canvas>
  );
}
