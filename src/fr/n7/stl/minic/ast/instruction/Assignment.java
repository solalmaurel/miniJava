/**
 * 
 */
package fr.n7.stl.minic.ast.instruction;

import fr.n7.stl.minic.ast.SemanticsUndefinedException;
import fr.n7.stl.minic.ast.expression.Expression;
import fr.n7.stl.minic.ast.expression.assignable.AssignableExpression;
import fr.n7.stl.minic.ast.instruction.declaration.FunctionDeclaration;
import fr.n7.stl.minic.ast.scope.Declaration;
import fr.n7.stl.minic.ast.scope.HierarchicalScope;
import fr.n7.stl.minic.ast.type.Type;
import fr.n7.stl.minic.ast.type.ArrayType;
import fr.n7.stl.minic.ast.type.AtomicType;
import fr.n7.stl.minic.ast.type.PointerType;
import fr.n7.stl.tam.ast.Fragment;
import fr.n7.stl.tam.ast.Register;
import fr.n7.stl.tam.ast.TAMFactory;
import fr.n7.stl.util.Logger;

/**
 * Implementation of the Abstract Syntax Tree node for an array type.
 * @author Marc Pantel
 *
 */
public class Assignment implements Instruction, Expression {

	protected Expression value;
	protected AssignableExpression assignable;

	/**
	 * Create an assignment instruction implementation from the assignable expression
	 * and the assigned value.
	 * @param _assignable Expression that can be assigned a value.
	 * @param _value Value assigned to the expression.
	 */
	public Assignment(AssignableExpression _assignable, Expression _value) {
		this.assignable = _assignable;
		this.value = _value;
		/* This attribute will be assigned to the appropriate value by the resolve action */
	}

	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return this.assignable + " = " + this.value.toString() + ";\n";
	}
	
	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.instruction.Instruction#collect(fr.n7.stl.block.ast.scope.HierarchicalScope)
	 */
	@Override
	public boolean collectAndPartialResolve(HierarchicalScope<Declaration> _scope) {
		boolean aCollect = this.assignable.collectAndPartialResolve(_scope);
		boolean vCollect = this.value.collectAndPartialResolve(_scope);
		return aCollect && vCollect;
		// throw new SemanticsUndefinedException( "Semantics collect is undefined in Assignment.");
	}
	
	@Override
	public boolean collectAndPartialResolve(HierarchicalScope<Declaration> _scope, FunctionDeclaration _container) {
		return this.collectAndPartialResolve(_scope);
	}

	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.instruction.Instruction#resolve(fr.n7.stl.block.ast.scope.HierarchicalScope)
	 */
	@Override
	public boolean completeResolve(HierarchicalScope<Declaration> _scope) {
		boolean aResolve= this.assignable.completeResolve(_scope);
		boolean vResolve= this.value.completeResolve(_scope);
		return aResolve && vResolve;
		// throw new SemanticsUndefinedException( "Semantics resolve is undefined in Assignment.");
	}

	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.expression.Expression#getType()
	 */
	@Override
	public Type getType() {
		return this.assignable.getType();
		//throw new SemanticsUndefinedException( "Semantics getType is undefined in Assignment.");
	}

	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.Instruction#checkType()
	 */
	@Override
	public boolean checkType() {
		Type tdecl = this.assignable.getType();
		Type tval = this.value.getType();
		if (tval.compatibleWith(tdecl)) {
			return true;
		} else {
			Logger.error("Type for assignment failed");
			return false;
		}


		// Type valueType = this.value.getType();
		// boolean res = this.assignable.getType().compatibleWith(valueType) || valueType.compatibleWith(this.assignable.getType());
		// if (!res) {
		// 	Logger.error("Error in Assignment " + this.assignable + ": " + this.assignable.getType() + " vs " + valueType);
		// }
		// return res;



		// Type typeOfValue = assignable.getType();
		// if(typeOfValue instanceof ArrayType arr){
		// 	typeOfValue = arr.getType();
		// 	if(typeOfValue.equalsTo(value.getType())){
		// 		return true;
		// 	} else {
		// 		Logger.error("Erreur de typage dans l'assignation du tableau :" + this.toString());
		// 		return false;
		// 	}
		// } else if(typeOfValue instanceof PointerType ptr){
		// 	typeOfValue = ptr.getPointedType();
		// 	if(typeOfValue.equalsTo(value.getType())){
		// 		return true;
		// 	} else {
		// 		Logger.error("Erreur de typage dans l'assignation du pointeur :" + this.toString());
		// 		return false;
		// 	}
		// } 
		// if(value.getType().compatibleWith(typeOfValue)){
		// 	return true;
		// }else{
		// 	Logger.error("Erreur de typage dans l'assignation :" + this.toString());
		// 	return false;
		// }
		//throw new SemanticsUndefinedException( "Semantics checkType is undefined in Assignment.");
	}
	
	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.Instruction#allocateMemory(fr.n7.stl.tam.ast.Register, int)
	 */
	@Override
	public int allocateMemory(Register _register, int _offset) {
		return _offset + this.value.getType().length();
		//throw new SemanticsUndefinedException( "Semantics allocateMemory is undefined in Assignment.");
	}

	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.Instruction#getCode(fr.n7.stl.tam.ast.TAMFactory)
	 */
	@Override
	public Fragment getCode(TAMFactory _factory) {
		Fragment code = _factory.createFragment();
		code.append(this.value.getCode(_factory));
		code.append(this.assignable.getCode(_factory));
		return code;
		//throw new SemanticsUndefinedException( "Semantics getCode is undefined in Assignment.");
	}

}
