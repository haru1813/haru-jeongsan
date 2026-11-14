// 브라우저 기본 <dialog> 를 React 로 감쌌다.
//   open 값이 바뀌면 showModal() / close() 를 불러준다 (ESC · 바깥 어둡게 처리는 브라우저가 해 준다).
import { useEffect, useRef, type ReactNode } from "react";

type Props = { open: boolean; onClose: () => void; children: ReactNode };

export function Dialog({ open, onClose, children }: Props) {
  const ref = useRef<HTMLDialogElement>(null);

  useEffect(() => {
    const dialog = ref.current;
    if (!dialog) return;
    if (open && !dialog.open) dialog.showModal();
    if (!open && dialog.open) dialog.close();
  }, [open]);

  return (
    <dialog ref={ref} onClose={onClose}>
      {open && children}
    </dialog>
  );
}
