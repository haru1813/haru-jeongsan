// 화면이 처음 뜰 때 API 를 불러오고, 무언가 바꾼 뒤 reload() 로 다시 불러온다.
//   ★alive 플래그★ — 응답이 오기 전에 화면을 떠나면, 사라진 컴포넌트에 setState 하지 않게 막는다.
import { useCallback, useEffect, useState, type DependencyList } from "react";

export function useLoad<T>(load: () => Promise<T>, deps: DependencyList = []) {
  const [data, setData] = useState<T | null>(null);
  const [loaded, setLoaded] = useState(false);  // ★"불러오는 중" 과 "불러왔더니 null" 을 구분한다★
  const [error, setError] = useState<string | null>(null);
  const [version, setVersion] = useState(0);

  useEffect(() => {
    let alive = true;
    load()
      .then((result) => {
        if (!alive) return;
        setData(result);
        setLoaded(true);
        setError(null);
      })
      .catch((e: Error) => {
        if (alive) setError(e.message);
      });
    return () => {
      alive = false;
    };
  }, [...deps, version]);

  const reload = useCallback(() => setVersion((v) => v + 1), []);
  return { data, loaded, error, reload };
}
