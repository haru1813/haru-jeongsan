import { Link } from "react-router-dom";
import type { Todo, TodoLevel } from "./types";

export const LEVEL_LABEL: Record<TodoLevel, string> = {
  VIOLATION: "법 위반",
  DUTY: "법적 의무",
  PENDING: "진행 중",
  TASK: "할 일",
};

export function TodoItem({ todo }: { todo: Todo }) {
  const level = todo.level.toLowerCase();
  return (
    <li className={level}>
      <span className={`lv ${level}`}>{LEVEL_LABEL[todo.level]}</span>
      <div className="todo-body">
        <span>{todo.text}</span>
        {todo.law && <small>{todo.law}</small>}
      </div>
      {todo.link && <Link to={todo.link} className="link">바로가기</Link>}
    </li>
  );
}
