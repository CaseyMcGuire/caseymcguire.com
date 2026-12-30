import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import {Page} from "react-pdf";

const DISTANCE_TO_RENDER_AHEAD = "1200px"

const styles = stylex.create({
  slot: (width: number, height: number) => ({
    width,
    minHeight: height,
    backgroundColor: '#FFFFFF',
    boxShadow: '0 1px 4px rgba(0, 0, 0, 0.2)',
  }),
});

type Props = {
  pageNumber: number,
  width: number,
  height: number,
  scrollRootRef: React.RefObject<HTMLDivElement | null>,
  onBecomeCurrent: (pageNumber: number) => void,
}

function PdfPageSlot(props: Props) {
  const slotRef = React.useRef<HTMLDivElement>(null)
  const isNearViewport = useIsNearViewport(slotRef, props.scrollRootRef)

  const {pageNumber, onBecomeCurrent} = props
  const reportAsCurrent = React.useCallback(() => onBecomeCurrent(pageNumber), [onBecomeCurrent, pageNumber])
  useOnCrossingViewportCenter(slotRef, props.scrollRootRef, reportAsCurrent)

  return (
    <div ref={slotRef} data-page-slot={props.pageNumber} sx={styles.slot(props.width, props.height)}>
      {isNearViewport && <Page pageNumber={props.pageNumber} width={props.width} loading={null} />}
    </div>
  )
}

export default React.memo(PdfPageSlot)

// Whether the element is on screen or within DISTANCE_TO_RENDER_AHEAD above or below it.
function useIsNearViewport(
  elementRef: React.RefObject<HTMLElement | null>,
  scrollRootRef: React.RefObject<HTMLElement | null>,
): boolean {
  const [isNearViewport, setIsNearViewport] = React.useState(false)

  React.useEffect(() => {
    const element = elementRef.current
    if (element == null) {
      return
    }

    const observer = new IntersectionObserver(
      entries => setIsNearViewport(entries[0].isIntersecting),
      {root: scrollRootRef.current, rootMargin: `${DISTANCE_TO_RENDER_AHEAD} 0px`},
    )
    observer.observe(element)

    return () => observer.disconnect()
  }, [elementRef, scrollRootRef])

  return isNearViewport
}

// Calls onCrossing each time the element comes to cover the vertical middle of the scroll area.
// The negative margins shrink the observed area to a line across that middle.
function useOnCrossingViewportCenter(
  elementRef: React.RefObject<HTMLElement | null>,
  scrollRootRef: React.RefObject<HTMLElement | null>,
  onCrossing: () => void,
) {
  React.useEffect(() => {
    const element = elementRef.current
    if (element == null) {
      return
    }

    const observer = new IntersectionObserver(
      entries => {
        if (entries[0].isIntersecting) {
          onCrossing()
        }
      },
      {root: scrollRootRef.current, rootMargin: "-50% 0px -50% 0px"},
    )
    observer.observe(element)

    return () => observer.disconnect()
  }, [elementRef, scrollRootRef, onCrossing])
}
