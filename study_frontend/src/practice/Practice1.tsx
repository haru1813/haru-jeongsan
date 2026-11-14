import React from 'react';

// 1. props를 받아와서 구조 분해 할당으로 name과 age를 꺼내 쓰는 컴포넌트
function PropsTest1({ name, age, children }: { name: string; age: number; children: React.ReactNode }) {
    return (
        <div>
            <h2>안녕하세요! 제 이름은 {name}이고, 나이는 {age}살입니다.</h2>
            {children}
        </div>
    );
}

type PropsTest2Props = {
    name: string;
    age: number;
    children: React.ReactNode;
};

function PropsTest2({ name, age, children }: PropsTest2Props) {
    return (
        <div>
            <h2>안녕하세요! 제 이름은 {name}이고, 나이는 {age}살입니다.</h2>
            {children}
        </div>
    );
}

// 2. 실제로 화면에 그려주는 부모 컴포넌트
export default function Practice1() {
    return (
        <div>
            <h1>Practice1 컴포넌트입니다.</h1>
            
            {/* PropsTest1에게 name과 age라는 데이터를 전달(props)해줍니다 */}
            <PropsTest1 name="홍길동" age={30}>
                <p>이것은 PropsTest1의 children입니다.</p>
            </PropsTest1>
            <PropsTest2 name="김철수" age={25}>
                <p>이것은 PropsTest2의 children입니다.</p>
            </PropsTest2>
        </div>
    );
}