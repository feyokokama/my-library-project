import React, { useEffect, useRef, useState } from 'react';
import '../styles/Book3D.css';

interface Book3DProps {
  frontCoverUrl?: string;
  backCoverUrl?: string;
  sideCoverUrl?: string;
  rightToLeft?: boolean;
  pageColor?: string; // ✅ make sure this is here
  maxCoverWidth?: number;
  maxCoverHeight?: number;
  minCoverWidth?: number;
  minCoverHeight?: number;
}


interface ImageLoadState {
  front: boolean;
  back: boolean;
  side: boolean;
}

const Book3D: React.FC<Book3DProps> = ({
  frontCoverUrl,
  backCoverUrl,
  sideCoverUrl,
  rightToLeft = false,
  pageColor = '#f3e9cf', // default page color
  maxCoverHeight = 450,
  maxCoverWidth = maxCoverHeight/1.5,
  minCoverHeight = 400,
  minCoverWidth = minCoverHeight/2,
}) => {

  const sceneRef = useRef<HTMLDivElement>(null);
  const boxRef = useRef<HTMLDivElement>(null);
  const frontFaceRef = useRef<HTMLDivElement>(null);
  const backFaceRef = useRef<HTMLDivElement>(null);
  const leftFaceRef = useRef<HTMLDivElement>(null);
  const rightFaceRef = useRef<HTMLDivElement>(null);
  
  const [imagesLoaded, setImagesLoaded] = useState<ImageLoadState>({
    front: false,
    back: false,
    side: false
  });

  // Helper function to constrain front cover dimensions
  const constrainCoverDimensions = (originalWidth: number, originalHeight: number): { width: number; height: number } => {
    let constrainedWidth = Math.max(minCoverWidth, Math.min(maxCoverWidth, originalWidth));
    let constrainedHeight = Math.max(minCoverHeight, Math.min(maxCoverHeight, originalHeight));
    
    // Maintain aspect ratio - scale down if needed
    const originalAspectRatio = originalWidth / originalHeight;
    const constrainedAspectRatio = constrainedWidth / constrainedHeight;
    
    if (constrainedAspectRatio > originalAspectRatio) {
      // Width is too wide compared to original ratio, reduce it
      constrainedWidth = constrainedHeight * originalAspectRatio;
      constrainedWidth = Math.max(minCoverWidth, constrainedWidth);
    } else if (constrainedAspectRatio < originalAspectRatio) {
      // Height is too tall compared to original ratio, reduce it
      constrainedHeight = constrainedWidth / originalAspectRatio;
      constrainedHeight = Math.max(minCoverHeight, constrainedHeight);
    }
    
    return { width: constrainedWidth, height: constrainedHeight };
  };

  useEffect(() => {
    if (!leftFaceRef.current || !rightFaceRef.current) return;

    const pagesFace = rightToLeft ? leftFaceRef.current : rightFaceRef.current;

    pagesFace.style.background = `
      repeating-linear-gradient(
        to right,
        ${pageColor ?? '#f3e9cf'},
        ${pageColor ?? '#f3e9cf'} 1px,
        rgb(220, 200, 160) 1px,
        rgb(220, 200, 160) 2px
      )
    `;
  }, [pageColor, rightToLeft]);


  useEffect(() => {
    const loadImages = async () => {
      const frontImg = new Image();
      const backImg = new Image();
      const sideImg = new Image();
      
      const newImagesLoaded: ImageLoadState = {
        front: false,
        back: false,
        side: false
      };

      // Load front cover
      if (frontCoverUrl) {
        try {
          await new Promise<void>((resolve, reject) => {
            frontImg.onload = () => {
              newImagesLoaded.front = true;
              resolve();
            };
            frontImg.onerror = () => {
              console.warn('Front cover failed to load');
              resolve();
            };
            frontImg.src = frontCoverUrl;
          });
        } catch (error) {
          console.warn('Front cover loading error:', error);
        }
      }

      // Load back cover
      if (backCoverUrl) {
        try {
          await new Promise<void>((resolve, reject) => {
            backImg.onload = () => {
              newImagesLoaded.back = true;
              resolve();
            };
            backImg.onerror = () => {
              console.warn('Back cover failed to load');
              resolve();
            };
            backImg.src = backCoverUrl;
          });
        } catch (error) {
          console.warn('Back cover loading error:', error);
        }
      }

      // Load side cover
      if (sideCoverUrl) {
        try {
          await new Promise<void>((resolve, reject) => {
            sideImg.onload = () => {
              newImagesLoaded.side = true;
              resolve();
            };
            sideImg.onerror = () => {
              console.warn('Side cover failed to load');
              resolve();
            };
            sideImg.src = sideCoverUrl;
          });
        } catch (error) {
          console.warn('Side cover loading error:', error);
        }
      }

      setImagesLoaded(newImagesLoaded);

      // Check if any images loaded
      const anyImagesLoaded = Object.values(newImagesLoaded).some(loaded => loaded);
      
      if (anyImagesLoaded) {
        adjustBookDimensions(frontImg, backImg, sideImg, newImagesLoaded);
      } else {
        showDefaultBook();
      }
    };

    loadImages();
  }, [frontCoverUrl, backCoverUrl, sideCoverUrl, rightToLeft, maxCoverWidth, maxCoverHeight, minCoverWidth, minCoverHeight]);

  // Helper function to slightly lighten or darken a hex color
  const shadeColor = (color: string, percent: number) => {
    let R = parseInt(color.substring(1,3),16);
    let G = parseInt(color.substring(3,5),16);
    let B = parseInt(color.substring(5,7),16);

    R = Math.min(255, Math.max(0, R + (R * percent)));
    G = Math.min(255, Math.max(0, G + (G * percent)));
    B = Math.min(255, Math.max(0, B + (B * percent)));

    return `rgb(${R},${G},${B})`;
  };

  // Example usage for pages
  const lighter = shadeColor(pageColor, 0.01); // 1% lighter
  const darker = shadeColor(pageColor, -0.75); // 75% darker

  const showDefaultBook = () => {
    if (!sceneRef.current || !boxRef.current || !frontFaceRef.current || 
        !backFaceRef.current || !leftFaceRef.current || !rightFaceRef.current) return;

    const scene = sceneRef.current;
    const box = boxRef.current;
    const frontFace = frontFaceRef.current;
    const backFace = backFaceRef.current;
    const leftFace = leftFaceRef.current;
    const rightFace = rightFaceRef.current;
    
    // Apply constraints to default dimensions (front cover drives everything)const defaultWidth = maxCoverWidth ?? 300;
    const { width: baseWidth, height: baseHeight } = constrainCoverDimensions(
      maxCoverWidth, // use max width as default base
      maxCoverHeight // use max height as default base
    );


    const spineWidth = Math.max(30, Math.min(80, baseHeight * 0.125));
    const spineTranslateZ = spineWidth / 2;
    
    box.style.width = `${baseWidth}px`;
    box.style.height = `${baseHeight}px`;
    scene.style.width = `${baseWidth + 100}px`;
    
    // Style all faces with default text/colors and borders
    const faces = [frontFace, backFace, leftFace, rightFace];
    faces.forEach(face => {
      face.style.backgroundImage = 'none';
      face.style.display = 'flex';
      face.style.alignItems = 'center';
      face.style.justifyContent = 'center';
      face.style.fontSize = '16px';
      face.style.fontWeight = 'bold';
      face.style.textAlign = 'center';
      face.style.color = '#333';
      face.style.fontFamily = 'Arial, sans-serif';
      face.style.border = '3px solid black'; // border added here
    });

    // Front face
    frontFace.style.width = `${baseWidth}px`;
    frontFace.style.height = `${baseHeight}px`;
    frontFace.style.transform = `rotateY(0deg) translateZ(${spineTranslateZ}px)`;
    frontFace.style.background = `linear-gradient(180deg, var(--text-color) 0%, var(--text-color) 100%)`;
    frontFace.innerHTML = '<div style="padding: 20px;">Front Cover</div>';
    
    // Back face  
    backFace.style.width = `${baseWidth}px`;
    backFace.style.height = `${baseHeight}px`;
    backFace.style.transform = `rotateY(180deg) translateZ(${spineTranslateZ}px)`;
    backFace.style.background = `linear-gradient(180deg, var(--text-color) 0%, var(--text-color) 100%)`;
    backFace.innerHTML = '<div style="padding: 20px;">Back Cover</div>';
    
    // Determine which face should be spine vs pages based on rightToLeft
    const spineFace = rightToLeft ? rightFace : leftFace;
    const pagesFace = rightToLeft ? leftFace : rightFace;
    
    // Configure spine face
    spineFace.style.width = `${spineWidth}px`;
    spineFace.style.height = `${baseHeight}px`;
    spineFace.style.background = `linear-gradient(180deg, var(--text-color) 0%, var(--text-color) 100%)`;
    spineFace.style.fontSize = '12px';
    spineFace.style.writingMode = 'vertical-rl';
    spineFace.innerHTML = '<div style="padding: 20px;">Side Cover</div>';
    spineFace.style.border = '3px solid black'; // You can change color/thickness/style
    
    if (rightToLeft) {
      // Spine on right side
      spineFace.style.transform = `rotateY(90deg) translateZ(${baseWidth - spineTranslateZ}px)`;
    } else {
      // Spine on left side (default)
      spineFace.style.transform = `rotateY(-90deg) translateZ(${spineTranslateZ}px)`;
    }

    // Configure pages face
    const rightFaceHeight = baseHeight - 15; // 10px less height
    const pageInset = 10;
    const verticalOffset = (baseHeight - rightFaceHeight) / 2;
    
    pagesFace.style.width = `${spineWidth}px`;
    pagesFace.style.height = `${rightFaceHeight}px`;
    
    // Page texture styling
    pagesFace.style.background = `
      repeating-linear-gradient(
        to right,
        ${pageColor},
        ${lighter} 1px,
        ${darker} 2px,
        ${pageColor} 3px
      )
    `;
    pagesFace.style.backgroundSize = `${spineWidth - pageInset}px 100%`;
    pagesFace.style.backgroundPosition = 'center';
    
    pagesFace.style.backgroundSize = `${spineWidth - pageInset}px 100%`;
    pagesFace.style.backgroundPosition = 'center';
    pagesFace.style.border = 'none';
    
    if (rightToLeft) {
      pagesFace.style.transform = `rotateY(-90deg) translateZ(${spineWidth / 2 - pageInset}px) translateY(${verticalOffset}px)`;
    } else {
      pagesFace.style.transform = `rotateY(90deg) translateZ(${baseWidth - spineTranslateZ - pageInset + 5}px) translateY(${verticalOffset}px)`;
    }

  };

  const adjustBookDimensions = (frontImg: HTMLImageElement, backImg: HTMLImageElement, sideImg: HTMLImageElement, loadedStates: ImageLoadState) => {
    if (!sceneRef.current || !boxRef.current || !frontFaceRef.current || 
        !backFaceRef.current || !leftFaceRef.current || !rightFaceRef.current) return;

    const scene = sceneRef.current;
    const box = boxRef.current;
    const frontFace = frontFaceRef.current;
    const backFace = backFaceRef.current;
    const leftFace = leftFaceRef.current;
    const rightFace = rightFaceRef.current;
    
    // Clear any default text styling
    const faces = [frontFace, backFace, leftFace, rightFace];
    faces.forEach(face => {
      face.innerHTML = '';
      face.style.display = 'block';
      face.style.fontSize = '';
      face.style.fontWeight = '';
      face.style.textAlign = '';
      face.style.color = '';
      face.style.alignItems = '';
      face.style.justifyContent = '';
      face.style.writingMode = '';
      face.style.border = '3px solid black'; // border added here
    });
    
    // Set front cover
    if (loadedStates.front && frontCoverUrl) {
      frontFace.style.backgroundImage = `url(${frontCoverUrl})`;
    } else {
      frontFace.style.background = 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)';
      frontFace.style.display = 'flex';
      frontFace.style.alignItems = 'center';
      frontFace.style.justifyContent = 'center';
      frontFace.style.color = 'white';
      frontFace.style.fontWeight = 'bold';
      frontFace.innerHTML = '📚<br>Front Cover<br>Missing';
      frontFace.style.border = '3px solid black'; // border added here
    }
    
    // Set back cover
    if (loadedStates.back && backCoverUrl) {
      backFace.style.backgroundImage = `url(${backCoverUrl})`;
    } else {
      backFace.style.background = 'linear-gradient(135deg, #764ba2 0%, #667eea 100%)';
      backFace.style.display = 'flex';
      backFace.style.alignItems = 'center';
      backFace.style.justifyContent = 'center';
      backFace.style.color = 'white';
      backFace.style.fontWeight = 'bold';
      backFace.innerHTML = '📖<br>Back Cover<br>Missing';
      backFace.style.border = '3px solid black'; // border added here
    }
    
    // Calculate initial dimensions from front cover image
    let frontCoverWidth = 360; // Default width
    let frontCoverHeight = 480; // Default height
    
    if (loadedStates.front && frontImg.naturalWidth && frontImg.naturalHeight) {
      frontCoverWidth = frontImg.naturalWidth;
      frontCoverHeight = frontImg.naturalHeight;
    }
    
    // Apply front cover constraints - this drives all other dimensions
    const { width: baseWidth, height: baseHeight } = constrainCoverDimensions(frontCoverWidth, frontCoverHeight);
    
    // Calculate spine width based on constrained front cover dimensions
    let spineWidthRatio = 0.1; // Default spine width ratio
    if (loadedStates.side && sideImg.naturalWidth && sideImg.naturalHeight) {
      spineWidthRatio = sideImg.naturalWidth / sideImg.naturalHeight;
    }
    
    const spineWidth = Math.max(20, Math.min(100, baseHeight * spineWidthRatio));
    const spineTranslateZ = spineWidth / 2;
    
    // Set box and scene dimensions based on constrained front cover
    box.style.width = `${baseWidth}px`;
    box.style.height = `${baseHeight}px`;
    scene.style.width = `${baseWidth + 100}px`;
    
    // Front face
    frontFace.style.width = `${baseWidth}px`;
    frontFace.style.height = `${baseHeight}px`;
    frontFace.style.transform = `rotateY(0deg) translateZ(${spineTranslateZ}px)`;
    
    // Back face
    backFace.style.width = `${baseWidth}px`;
    backFace.style.height = `${baseHeight}px`;
    backFace.style.transform = `rotateY(180deg) translateZ(${spineTranslateZ}px)`;
    
    // Determine which face should be spine vs pages based on rightToLeft
    const spineFace = rightToLeft ? rightFace : leftFace;
    const pagesFace = rightToLeft ? leftFace : rightFace;
    
    // Configure spine face
    spineFace.style.width = `${spineWidth}px`;
    spineFace.style.height = `${baseHeight}px`;
    
    if (loadedStates.side && sideCoverUrl) {
      spineFace.style.backgroundImage = `url(${sideCoverUrl})`;
    } else {
      spineFace.style.background = 'linear-gradient(180deg, #667eea 0%, #764ba2 100%)';
      spineFace.style.display = 'flex';
      spineFace.style.alignItems = 'center';
      spineFace.style.justifyContent = 'center';
      spineFace.style.color = 'white';
      spineFace.style.fontWeight = 'bold';
      spineFace.style.fontSize = '10px';
      spineFace.style.writingMode = 'vertical-rl';
      spineFace.innerHTML = 'SPINE';
      spineFace.style.border = '3px solid black'; // border added here
    }
    
    if (rightToLeft) {
      // Spine on right side
      spineFace.style.transform = `rotateY(90deg) translateZ(${baseWidth - spineTranslateZ}px)`;
    } else {
      // Spine on left side (default)
      spineFace.style.transform = `rotateY(-90deg) translateZ(${spineTranslateZ}px)`;
    }
    
    const rightFaceHeight = baseHeight - 10; // 10px less height
    const pageInset = 10;
    const verticalOffset = (baseHeight - rightFaceHeight) / 2;

    pagesFace.style.width = `${spineWidth}px`;
    pagesFace.style.height = `${rightFaceHeight}px`;

    pagesFace.style.background = `
      repeating-linear-gradient(
        to right,
        ${pageColor},
        ${lighter} 1px,
        ${darker} 2px,
        ${pageColor} 3px
      )
    `;
    pagesFace.style.backgroundSize = `${spineWidth - pageInset}px 100%`;
    pagesFace.style.backgroundPosition = 'center';

    pagesFace.style.backgroundSize = `${spineWidth - pageInset}px 100%`;
    pagesFace.style.backgroundPosition = 'center';
    pagesFace.style.border = 'none';

    if (rightToLeft) {
      pagesFace.style.transform = `rotateY(-90deg) translateZ(${spineWidth / 2 - pageInset}px) translateY(${verticalOffset}px)`;
    } else {
      pagesFace.style.transform = `rotateY(90deg) translateZ(${baseWidth - spineTranslateZ - pageInset + 5}px) translateY(${verticalOffset}px)`;
    }



  };

  return (
    <div className="scene" ref={sceneRef}>
      <div className="box" ref={boxRef}>
        <div className="box__face box__face--front" ref={frontFaceRef}></div>
        <div className="box__face box__face--back" ref={backFaceRef}></div>
        <div className="box__face box__face--left" ref={leftFaceRef}></div>
        <div className="box__face box__face--right" ref={rightFaceRef}></div>
      </div>
    </div>
  );
};

export default Book3D;