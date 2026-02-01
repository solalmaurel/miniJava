/**
 * 
 */
package fr.n7.stl.minic.ast.expression.accessible;

import fr.n7.stl.minic.ast.SemanticsUndefinedException;
import fr.n7.stl.minic.ast.expression.assignable.AssignableExpression;
import fr.n7.stl.minic.ast.expression.assignable.VariableAssignment;
import fr.n7.stl.minic.ast.instruction.declaration.VariableDeclaration;
import fr.n7.stl.minic.ast.scope.Declaration;
import fr.n7.stl.minic.ast.scope.HierarchicalScope;
import fr.n7.stl.minic.ast.type.AtomicType;
import fr.n7.stl.minic.ast.type.NamedType;
import fr.n7.stl.minic.ast.type.PointerType;
import fr.n7.stl.minic.ast.type.Type;
import fr.n7.stl.tam.ast.Fragment;
import fr.n7.stl.tam.ast.TAMFactory;
import fr.n7.stl.util.Logger;

/**
* Implementation of the Abstract Syntax Tree node for accessing an expression address.
* @author Marc Pantel
*
*/
public class AddressAccess implements AccessibleExpression {

	protected AssignableExpression assignable;

	public AddressAccess(AssignableExpression _assignable) {
		this.assignable = _assignable;
	}
	
	@Override
	public String toString() {
		return "& " + this.assignable.toString();
	}
	
	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.expression.Expression#collect(fr.n7.stl.block.ast.scope.Scope)
	 */
	@Override
	public boolean collectAndPartialResolve(HierarchicalScope<Declaration> _scope) {
		// throw new SemanticsUndefinedException( "collect is undefined in AddressAccess.");	
		return this.assignable.collectAndPartialResolve(_scope);
	}

	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.expression.Expression#resolve(fr.n7.stl.block.ast.scope.Scope)
	 */
	@Override
	public boolean completeResolve(HierarchicalScope<Declaration> _scope) {
		// throw new SemanticsUndefinedException( "resolve is undefined in AddressAccess.");	
		return this.assignable.completeResolve(_scope);
	}
	
	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.Expression#getType()
	 */
	@Override
	public Type getType() {
		// throw new SemanticsUndefinedException( "getType is undefined in AddressAccess.");
		Type type = this.assignable.getType();
		if (type instanceof NamedType nameT) {
			type = nameT.getType();
		}
		// L'opérateur & (adresse) retourne un pointeur vers le type de l'expression
		return new PointerType(type);
	}
	
	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.Expression#getCode(fr.n7.stl.tam.ast.TAMFactory)
	 */
	@Override
	public Fragment getCode(TAMFactory _factory) {
		// throw new SemanticsUndefinedException( "getCode is undefined in AddressAccess.");
		Fragment code = _factory.createFragment();
		
		// Pour l'opérateur & (adresse), on veut l'adresse de la variable, pas sa valeur
		if (this.assignable instanceof VariableAssignment varAssign) {
			// Accès direct à la déclaration de variable pour obtenir son adresse
			VariableDeclaration declaration = varAssign.getDeclaration();
			code.add(_factory.createLoadA(declaration.getRegister(), declaration.getOffset()));
		} else {
			// Pour les autres cas, utiliser le code de l'assignable
			code.append(this.assignable.getCode(_factory));
		}
		
		return code;
	}

}
